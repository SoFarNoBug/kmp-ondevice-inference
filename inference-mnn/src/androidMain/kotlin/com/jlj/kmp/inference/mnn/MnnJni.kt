package com.jlj.kmp.inference.mnn

/**
 * @CreateDate: 2026/11/27
 * @Author: SoFarNoBug
 * @Description: JNI 入口，对应 libinference_mnn_jni.so。
 */
internal object MnnJni {
    interface DeltaListener {
        /** @return true 请求停止生成 */
        fun onDelta(delta: String): Boolean
    }

    external fun nativeCreate(configPath: String, errorOut: Array<String?>): Long

    external fun nativeSetConfig(handle: Long, json: String, errorOut: Array<String?>): Boolean

    external fun nativeGenerate(
        handle: Long,
        prompt: String,
        maxNewTokens: Int,
        listener: DeltaListener?,
        errorOut: Array<String?>,
    ): Int

    external fun nativeRequestStop(handle: Long)

    external fun nativeLastPromptTokens(handle: Long): Int

    external fun nativeLastGenTokens(handle: Long): Int

    external fun nativeRelease(handle: Long)
}
