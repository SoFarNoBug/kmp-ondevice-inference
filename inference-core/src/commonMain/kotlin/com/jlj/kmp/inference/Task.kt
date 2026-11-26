package com.jlj.kmp.inference

/**
 * @CreateDate: 2026/11/26
 * @Author: SoFarNoBug
 * @Description: 推理任务密封层次；首版实现 TextGeneration。
 */
sealed class Task

/**
 * 业务自行拼好的完整 prompt；多轮上下文不由运行时保存。
 */
data class TextGeneration(
    val prompt: String,
    val kvMode: KvMode = KvMode.Full,
) : Task()
