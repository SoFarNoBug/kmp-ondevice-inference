package com.jlj.kmp.inference.demo.ui

/**
 * @CreateDate: 2026/11/27
 * @Author: SoFarNoBug
 * @Description: Demo 聊天态与可读运行指标。
 */
data class DemoUiState(
    val prompt: String = "",
    val maxTokens: Int = DemoMaxTokens.DEFAULT,
    val messages: List<ChatMessage> = emptyList(),
    /** 当前流式写入的 assistant 气泡 id；空闲为 null。 */
    val streamingAssistantId: Long? = null,
    val busy: Boolean = false,
    val phase: String = "空闲",
    val lastError: String? = null,
    val debugExpanded: Boolean = false,
    val runStats: RunStats = RunStats(),
)

/**
 * 给人看的运行监控：耗时 / token / 吞吐。
 * 时间为毫秒；null 表示尚未发生或本轮不适用。
 */
data class RunStats(
    val extractMs: Long? = null,
    val loadMs: Long? = null,
    /** 点击发送 → 首个输出字（TTFT）。 */
    val firstTokenMs: Long? = null,
    /** 点击发送 → 本轮结束。 */
    val totalMs: Long? = null,
    val promptTokens: Int? = null,
    val genTokens: Int? = null,
    val maxTokens: Int? = null,
    val outputChars: Int = 0,
    /** 生成阶段吞吐：genTokens / (totalMs - firstTokenMs 或 totalMs)。 */
    val tokensPerSec: Double? = null,
    val note: String? = null,
)

enum class ChatRole {
    User,
    Assistant,
}

data class ChatMessage(
    val id: Long,
    val role: ChatRole,
    val text: String,
)

object DemoMaxTokens {
    const val DEFAULT: Int = 512
    val choices: List<Int> = listOf(256, 512, 1024, 2048, 4096)
}
