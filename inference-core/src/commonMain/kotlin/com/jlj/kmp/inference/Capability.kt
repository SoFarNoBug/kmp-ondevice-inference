package com.jlj.kmp.inference

import kotlin.reflect.KClass

/**
 * @CreateDate: 2026/11/26
 * @Author: SoFarNoBug
 * @Description: Provider 能力说明书——硬栏为承诺；hint 栏可空、不得当硬保证。
 */
data class Capability(
    val supportedTasks: Set<KClass<out Task>>,
    val streamingText: Boolean,
    val backends: Set<ComputeBackend>,
    val kvCacheReuse: Boolean,
    val contextLengthHint: Int? = null,
    val multimodalHint: Boolean? = null,
)
