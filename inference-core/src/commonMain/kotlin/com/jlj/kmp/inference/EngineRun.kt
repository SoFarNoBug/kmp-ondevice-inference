package com.jlj.kmp.inference

/**
 * @CreateDate: 2026/11/26
 * @Author: SoFarNoBug
 * @Description: Provider 提供的推理体；在库后台调度器上调用。
 */
fun interface EngineRun {
    /**
     * @param emit 发送事件（PartialText / FinalText / Done / Error 等）。不要发 Cancelled；
     *             stop / 取消 collect 时由 Session 控制器负责发 Cancelled。
     * @param isStopRequested 为 true 表示已请求 stop() 或取消了 collect。
     */
    suspend fun invoke(
        task: Task,
        options: Map<String, Any?>,
        emit: suspend (InferenceEvent) -> Unit,
        isStopRequested: () -> Boolean,
    )
}
