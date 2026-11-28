package com.jlj.kmp.inference.mnn

/**
 * @CreateDate: 2026/11/27
 * @Author: SoFarNoBug
 * @Description: 平台原生桥；Android 接 JNI，其它端预研不可用。
 */
internal expect object MnnNativeBridge {
    val isAvailable: Boolean

    /** Human-readable reason when [isAvailable] is false (platform-specific). */
    val unavailableReason: String

    /**
     * @param configPath 已解析的 config.json 绝对路径
     * @return 原生句柄；失败抛 [com.jlj.kmp.inference.InferenceException]
     */
    fun open(configPath: String): Long

    fun setConfig(handle: Long, json: String)

    /**
     * @param onDelta 返回 true 请求停止
     * @return 0 正常结束，1 用户停止，其它为失败（抛异常）
     */
    fun generate(
        handle: Long,
        prompt: String,
        maxNewTokens: Int,
        onDelta: (String) -> Boolean,
    ): Int

    fun requestStop(handle: Long)

    /** Prompt tokens counted in the last generate; 0 if unknown. */
    fun lastPromptTokens(handle: Long): Int

    /** Newly generated tokens in the last generate; 0 if unknown. */
    fun lastGenTokens(handle: Long): Int

    fun release(handle: Long)
}
