package com.jlj.kmp.inference

/**
 * @CreateDate: 2026/11/26
 * @Author: SoFarNoBug
 * @Description: core 约定的通用 options 键；已知键拼错/非法则同步失败（ADR 0008）。
 */
object InferenceOptions {
    const val NUM_THREADS = "numThreads"
    const val MAX_TOKENS = "maxTokens"

    /**
     * 校验已知键拼写（大小写敏感）与取值类型。
     * 引擎私有键原样透传。
     */
    fun validateKnownOptions(options: Map<String, Any?>) {
        for ((key, value) in options) {
            val lower = key.lowercase()
            if (lower == NUM_THREADS.lowercase() && key != NUM_THREADS) {
                throw InferenceException(
                    InferenceErrorCode.InferenceFailed,
                    "Unknown option key '$key'; did you mean '$NUM_THREADS'?",
                )
            }
            if (lower == MAX_TOKENS.lowercase() && key != MAX_TOKENS) {
                throw InferenceException(
                    InferenceErrorCode.InferenceFailed,
                    "Unknown option key '$key'; did you mean '$MAX_TOKENS'?",
                )
            }
            when (key) {
                NUM_THREADS -> {
                    val n = value as? Number
                        ?: throw InferenceException(
                            InferenceErrorCode.InferenceFailed,
                            "$NUM_THREADS must be a Number",
                        )
                    if (n.toInt() <= 0) {
                        throw InferenceException(
                            InferenceErrorCode.InferenceFailed,
                            "$NUM_THREADS must be > 0",
                        )
                    }
                }
                MAX_TOKENS -> {
                    val n = value as? Number
                        ?: throw InferenceException(
                            InferenceErrorCode.InferenceFailed,
                            "$MAX_TOKENS must be a Number",
                        )
                    if (n.toInt() <= 0) {
                        throw InferenceException(
                            InferenceErrorCode.InferenceFailed,
                            "$MAX_TOKENS must be > 0",
                        )
                    }
                }
                else -> Unit
            }
        }
    }

    fun merge(defaults: Map<String, Any?>, overrides: Map<String, Any?>?): Map<String, Any?> {
        if (overrides.isNullOrEmpty()) return defaults
        return defaults + overrides
    }
}
