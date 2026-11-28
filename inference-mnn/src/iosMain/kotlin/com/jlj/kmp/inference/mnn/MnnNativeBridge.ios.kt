package com.jlj.kmp.inference.mnn

import com.jlj.kmp.inference.InferenceErrorCode
import com.jlj.kmp.inference.InferenceException

/**
 * @CreateDate: 2026/11/27
 * @Author: SoFarNoBug
 * @Description: iOS actual：预研不链 MNN。
 */
internal actual object MnnNativeBridge {
    actual val isAvailable: Boolean
        get() = false

    actual val unavailableReason: String
        get() = "MNN native is Android-only in pre-research (iOS stub)"

    actual fun open(configPath: String): Long {
        throw InferenceException(
            InferenceErrorCode.LoadFailed,
            unavailableReason,
        )
    }

    actual fun setConfig(handle: Long, json: String) {
        throw InferenceException(
            InferenceErrorCode.InferenceFailed,
            unavailableReason,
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
            unavailableReason,
        )
    }

    actual fun requestStop(handle: Long) = Unit

    actual fun lastPromptTokens(handle: Long): Int = 0

    actual fun lastGenTokens(handle: Long): Int = 0

    actual fun release(handle: Long) = Unit
}
