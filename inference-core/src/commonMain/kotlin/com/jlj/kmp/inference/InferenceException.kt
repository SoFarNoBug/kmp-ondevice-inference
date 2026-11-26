package com.jlj.kmp.inference

/**
 * @CreateDate: 2026/11/26
 * @Author: SoFarNoBug
 * @Description: 启动期失败：在推理开始前由 load/run 同步抛出。
 */
class InferenceException(
    val code: InferenceErrorCode,
    message: String? = null,
    cause: Throwable? = null,
) : Exception(message ?: code.name, cause)
