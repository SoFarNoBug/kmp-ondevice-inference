package com.jlj.kmp.inference

/**
 * @CreateDate: 2026/11/26
 * @Author: SoFarNoBug
 * @Description: 引擎 SPI 入口；每引擎一 Provider 包（ADR 0002/0007）。
 */
interface Provider {
    val capability: Capability

    suspend fun createSession(model: ModelRef): Session
}
