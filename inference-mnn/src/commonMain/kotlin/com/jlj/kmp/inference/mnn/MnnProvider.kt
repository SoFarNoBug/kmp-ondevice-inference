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

/**
 * @CreateDate: 2026/11/26
 * @Author: SoFarNoBug
 * @Description: MNN Provider 桩——能力声明 + load 校验；原生绑定后置。
 */
class MnnProvider : Provider {
    override val capability: Capability = Capability(
        supportedTasks = setOf(TextGeneration::class),
        streamingText = true,
        backends = setOf(ComputeBackend.CPU),
        kvCacheReuse = false,
    )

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
        return ControlledSession(
            capability = capability,
            modelOptions = model.options,
            engineRun = EngineRun { _, _, emit, isStopRequested ->
                if (isStopRequested()) return@EngineRun
                emit(
                    InferenceEvent.Error(
                        InferenceErrorCode.InferenceFailed,
                        "MNN native not linked",
                    ),
                )
            },
        )
    }
}
