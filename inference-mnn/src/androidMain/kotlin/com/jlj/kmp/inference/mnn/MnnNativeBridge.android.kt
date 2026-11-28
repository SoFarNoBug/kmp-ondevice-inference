package com.jlj.kmp.inference.mnn

import com.jlj.kmp.inference.InferenceErrorCode
import com.jlj.kmp.inference.InferenceException

/**
 * @CreateDate: 2026/11/27
 * @Author: SoFarNoBug
 * @Description: Android actual：加载 JNI 并转发。
 */
internal actual object MnnNativeBridge {
    private val _loaded: Boolean = try {
        System.loadLibrary("inference_mnn_jni")
        true
    } catch (_: UnsatisfiedLinkError) {
        false
    }

    actual val isAvailable: Boolean
        get() = _loaded

    actual val unavailableReason: String
        get() = "MNN native library not linked (place prebuilt + rebuild)"

    actual fun open(configPath: String): Long {
        ensureLoaded()
        val errorOut = arrayOfNulls<String>(1)
        val handle = MnnJni.nativeCreate(configPath, errorOut)
        if (handle == 0L) {
            throw InferenceException(
                InferenceErrorCode.LoadFailed,
                errorOut[0] ?: "MNN nativeCreate failed",
            )
        }
        return handle
    }

    actual fun setConfig(handle: Long, json: String) {
        ensureLoaded()
        val errorOut = arrayOfNulls<String>(1)
        val ok = MnnJni.nativeSetConfig(handle, json, errorOut)
        if (!ok) {
            throw InferenceException(
                InferenceErrorCode.InferenceFailed,
                errorOut[0] ?: "MNN nativeSetConfig failed",
            )
        }
    }

    actual fun generate(
        handle: Long,
        prompt: String,
        maxNewTokens: Int,
        onDelta: (String) -> Boolean,
    ): Int {
        ensureLoaded()
        val errorOut = arrayOfNulls<String>(1)
        val rc = MnnJni.nativeGenerate(
            handle,
            prompt,
            maxNewTokens,
            object : MnnJni.DeltaListener {
                override fun onDelta(delta: String): Boolean = onDelta(delta)
            },
            errorOut,
        )
        if (rc < 0) {
            throw InferenceException(
                InferenceErrorCode.InferenceFailed,
                errorOut[0] ?: "MNN nativeGenerate failed",
            )
        }
        return rc
    }

    actual fun requestStop(handle: Long) {
        if (!_loaded) return
        MnnJni.nativeRequestStop(handle)
    }

    actual fun lastPromptTokens(handle: Long): Int {
        if (!_loaded || handle == 0L) return 0
        return MnnJni.nativeLastPromptTokens(handle)
    }

    actual fun lastGenTokens(handle: Long): Int {
        if (!_loaded || handle == 0L) return 0
        return MnnJni.nativeLastGenTokens(handle)
    }

    actual fun release(handle: Long) {
        if (!_loaded || handle == 0L) return
        MnnJni.nativeRelease(handle)
    }

    private fun ensureLoaded() {
        if (!_loaded) {
            throw InferenceException(
                InferenceErrorCode.LoadFailed,
                unavailableReason,
            )
        }
    }
}
