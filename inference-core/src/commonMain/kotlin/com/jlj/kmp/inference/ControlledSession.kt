package com.jlj.kmp.inference

import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/**
 * @CreateDate: 2026/11/26
 * @Author: SoFarNoBug
 * @Description: Session 生命周期执行器（冷流、单活跃 collect、stop/close），包裹 EngineRun。
 */
class ControlledSession(
    private val capability: Capability,
    private val modelOptions: Map<String, Any?>,
    private val engineRun: EngineRun,
    private val onClosed: () -> Unit = {},
    private val inferenceDispatcher: CoroutineDispatcher = Dispatchers.Default,
) : Session {
    private val mutex = Mutex()
    private var closed = false
    private var running = false
    private var activeJob: Job? = null
    @Volatile
    private var stopRequested = false

    override fun run(
        task: Task,
        options: Map<String, Any?>?,
    ): Flow<InferenceEvent> {
        if (closed) {
            throw InferenceException(InferenceErrorCode.SessionClosed, "Session is closed")
        }
        if (running) {
            throw InferenceException(
                InferenceErrorCode.AlreadyRunning,
                "A run is already in progress",
            )
        }
        ensureTaskSupported(task)
        ensureKvModeAllowed(task)
        val merged = InferenceOptions.merge(modelOptions, options)
        InferenceOptions.validateKnownOptions(merged)

        return callbackFlow {
            mutex.withLock {
                if (closed) {
                    throw InferenceException(InferenceErrorCode.SessionClosed, "Session is closed")
                }
                if (running) {
                    throw InferenceException(
                        InferenceErrorCode.AlreadyRunning,
                        "Only one active collect is allowed",
                    )
                }
                running = true
                stopRequested = false
            }

            val job = launch(inferenceDispatcher) {
                var emittedTerminal = false
                try {
                    engineRun.invoke(
                        task = task,
                        options = merged,
                        emit = { event ->
                            if (!stopRequested) {
                                val ok = trySend(event)
                                if (ok.isSuccess &&
                                    (event is InferenceEvent.Done ||
                                        event is InferenceEvent.Cancelled ||
                                        event is InferenceEvent.Error)
                                ) {
                                    emittedTerminal = true
                                }
                            }
                        },
                        isStopRequested = { stopRequested },
                    )
                    if (stopRequested && !emittedTerminal) {
                        trySend(InferenceEvent.Cancelled)
                    }
                } finally {
                    mutex.withLock {
                        running = false
                        activeJob = null
                    }
                    close()
                }
            }

            mutex.withLock { activeJob = job }

            awaitClose {
                stopRequested = true
                job.cancel()
            }
        }
    }

    /** 协作式停止：引擎观察 isStopRequested 后返回；仍在 collect 时可发出 Cancelled。 */
    override fun stop() {
        stopRequested = true
    }

    override fun close() {
        if (closed) return
        stop()
        activeJob?.cancel()
        closed = true
        onClosed()
    }

    private fun ensureTaskSupported(task: Task) {
        if (task::class !in capability.supportedTasks) {
            throw InferenceException(
                InferenceErrorCode.UnsupportedTask,
                "Task ${task::class.simpleName} is not supported",
            )
        }
    }

    private fun ensureKvModeAllowed(task: Task) {
        if (task !is TextGeneration) return
        if (task.kvMode == KvMode.Full) return
        if (!capability.kvCacheReuse) {
            throw InferenceException(
                InferenceErrorCode.UnsupportedTask,
                "kvCacheReuse=false; ${task.kvMode} is not supported",
            )
        }
    }
}
