package com.jlj.kmp.inference

import kotlinx.coroutines.flow.Flow

/**
 * @CreateDate: 2026/11/26
 * @Author: SoFarNoBug
 * @Description: 已加载模型句柄；冷流 run；stop/close 生命周期（ADR 0007）。
 */
interface Session {
    fun run(
        task: Task,
        options: Map<String, Any?>? = null,
    ): Flow<InferenceEvent>

    fun stop()

    fun close()
}
