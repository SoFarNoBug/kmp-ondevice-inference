package com.jlj.kmp.inference.mnn

import com.jlj.kmp.inference.Capability
import com.jlj.kmp.inference.ComputeBackend
import com.jlj.kmp.inference.ControlledSession
import com.jlj.kmp.inference.EngineRun
import com.jlj.kmp.inference.InferenceErrorCode
import com.jlj.kmp.inference.InferenceEvent
import com.jlj.kmp.inference.InferenceException
import com.jlj.kmp.inference.InferenceOptions
import com.jlj.kmp.inference.ModelRef
import com.jlj.kmp.inference.Provider
import com.jlj.kmp.inference.Session
import com.jlj.kmp.inference.TextGeneration
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/**
 * @CreateDate: 2026/11/26
 * @Author: SoFarNoBug
 * @Description: MNN Provider；Android 真链原生，其它端 load 失败。
 */
class MnnProvider : Provider {
    override val capability: Capability = Capability(
        supportedTasks = setOf(TextGeneration::class),
        streamingText = true,
        backends = setOf(ComputeBackend.CPU),
        kvCacheReuse = false,
    )

    companion object {
        /** Engine-private option: Boolean. false = prompt already ChatML-templated. */
        const val OPTION_USE_TEMPLATE: String = "useTemplate"
    }

    override suspend fun createSession(model: ModelRef): Session {
        InferenceOptions.validateKnownOptions(model.options)
        val path = model.path.trim()
        if (path.isEmpty()) {
            throw InferenceException(InferenceErrorCode.ModelNotFound, "Model path is empty")
        }
        val format = model.format?.lowercase()
        if (format != null && format != "auto" && format != "mnn") {
            throw InferenceException(
                InferenceErrorCode.FormatMismatch,
                "MnnProvider expects format mnn|auto, got '$format'",
            )
        }
        if (!MnnNativeBridge.isAvailable) {
            throw InferenceException(
                InferenceErrorCode.LoadFailed,
                "MNN native library not linked (place prebuilt + rebuild)",
            )
        }
        val configPath = resolveConfigPath(path)
        val handle = MnnNativeBridge.open(configPath)
        // Serialize generate vs release so close() cannot destroy Llm mid-generate (P0-crash).
        val nativeGate = Mutex()
        return ControlledSession(
            capability = capability,
            modelOptions = model.options,
            onClosed = {
                MnnNativeBridge.requestStop(handle)
                runBlocking {
                    nativeGate.withLock {
                        MnnNativeBridge.release(handle)
                    }
                }
            },
            engineRun = mnnEngineRun(handle, nativeGate),
        )
    }
}

private fun mnnEngineRun(handle: Long, nativeGate: Mutex): EngineRun {
    return EngineRun { task, options, emit, isStopRequested ->
        if (task !is TextGeneration) {
            emit(
                InferenceEvent.Error(
                    InferenceErrorCode.UnsupportedTask,
                    "Only TextGeneration is supported",
                ),
            )
            return@EngineRun
        }
        if (isStopRequested()) return@EngineRun

        val maxTokens = (options[InferenceOptions.MAX_TOKENS] as? Number)?.toInt() ?: 128
        val numThreads = (options[InferenceOptions.NUM_THREADS] as? Number)?.toInt()
        // Engine-private: when false, caller supplies a fully templated prompt (e.g. ChatML).
        val useTemplate = (options[MnnProvider.OPTION_USE_TEMPLATE] as? Boolean) ?: true
        try {
            val configJson = buildString {
                append('{')
                append("\"reuse_kv\":false")
                append(",\"async\":false")
                append(",\"use_template\":")
                append(useTemplate)
                if (numThreads != null) {
                    append(",\"thread_num\":")
                    append(numThreads)
                }
                append(",\"max_new_tokens\":")
                append(maxTokens)
                append('}')
            }

            coroutineScope {
                // UNLIMITED：JNI 同步回调里 trySend 不因背压丢字
                val deltas = Channel<String>(Channel.UNLIMITED)
                val result = CompletableDeferred<Int>()
                val worker = launch(Dispatchers.IO) {
                    try {
                        nativeGate.withLock {
                            MnnNativeBridge.setConfig(handle, configJson)
                            if (isStopRequested()) {
                                result.complete(1)
                                return@withLock
                            }
                            val rc = MnnNativeBridge.generate(
                                handle = handle,
                                prompt = task.prompt,
                                maxNewTokens = maxTokens,
                                onDelta = { delta ->
                                    if (isStopRequested()) {
                                        MnnNativeBridge.requestStop(handle)
                                        true
                                    } else {
                                        deltas.trySend(delta)
                                        false
                                    }
                                },
                            )
                            result.complete(rc)
                        }
                    } catch (t: Throwable) {
                        if (!result.isCompleted) {
                            result.completeExceptionally(t)
                        }
                    } finally {
                        deltas.close()
                    }
                }

                val full = StringBuilder()
                try {
                    for (delta in deltas) {
                        full.append(delta)
                        emit(InferenceEvent.PartialText(delta))
                        if (isStopRequested()) {
                            MnnNativeBridge.requestStop(handle)
                        }
                    }
                    val rc = result.await()
                    if (isStopRequested() || rc == 1) {
                        return@coroutineScope
                    }
                    val promptTokens = MnnNativeBridge.lastPromptTokens(handle)
                    val genTokens = MnnNativeBridge.lastGenTokens(handle)
                    emit(
                        InferenceEvent.Progress(
                            message = "stats promptTokens=$promptTokens genTokens=$genTokens",
                        ),
                    )
                    emit(InferenceEvent.FinalText(full.toString()))
                    emit(InferenceEvent.Done)
                } finally {
                    MnnNativeBridge.requestStop(handle)
                    worker.join()
                }
            }
        } catch (e: InferenceException) {
            if (!isStopRequested()) {
                emit(InferenceEvent.Error(e.code, e.message))
            }
        } catch (e: Exception) {
            if (!isStopRequested()) {
                emit(
                    InferenceEvent.Error(
                        InferenceErrorCode.InferenceFailed,
                        e.message ?: "MNN generate failed",
                    ),
                )
            }
        }
    }
}

/**
 * Resolve ModelRef.path to a config.json path.
 * Accepts either the file itself or a model directory containing config.json.
 */
internal fun resolveConfigPath(path: String): String {
    val trimmed = path.trim()
    if (trimmed.endsWith("config.json", ignoreCase = true)) {
        return trimmed
    }
    val sep = if (trimmed.contains('\\') && !trimmed.contains('/')) '\\' else '/'
    return if (trimmed.endsWith('/') || trimmed.endsWith('\\')) {
        trimmed + "config.json"
    } else {
        trimmed + sep + "config.json"
    }
}
