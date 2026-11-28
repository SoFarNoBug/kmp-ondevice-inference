package com.jlj.kmp.inference.mnn

import com.jlj.kmp.inference.InferenceErrorCode
import com.jlj.kmp.inference.InferenceException

/**
 * @CreateDate: 2026/11/28
 * @Author: SoFarNoBug
 * @Description: Ohos actual：预研冒烟 stub，不链 MNN。
 */
internal actual object MnnNativeBridge {
    actual val isAvailable: Boolean
        get() = false

    actual fun open(configPath: String): Long {
        throw InferenceException(
            InferenceErrorCode.LoadFailed,
            "MNN native is Android-only in pre-research",
        )
    }

    actual fun setConfig(handle: Long, json: String) {
        throw InferenceException(
            InferenceErrorCode.InferenceFailed,
            "MNN native is Android-only in pre-research",
        )
    }

    actual fun generate(
        handle: Long,
        prompt: String,
        maxNewTokens: Int,
        onDelta: (String) -> Boolean,
    ): Int {
        throw InferenceException(
            InferenceErrorCode.InferenceFailed,
            "MNN native is Android-only in pre-research",
        )
    }

    actual fun requestStop(handle: Long) = Unit

    actual fun lastPromptTokens(handle: Long): Int = 0

    actual fun lastGenTokens(handle: Long): Int = 0

    actual fun release(handle: Long) = Unit
}
