package com.jlj.kmp.inference

/**
 * @CreateDate: 2026/11/26
 * @Author: SoFarNoBug
 * @Description: 本地模型加载入参：路径 + 可选格式提示 + options 映射。
 */
data class ModelRef(
    val path: String,
    val format: String? = "auto",
    val options: Map<String, Any?> = emptyMap(),
)
