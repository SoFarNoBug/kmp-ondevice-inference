package com.jlj.kmp.inference.demo

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.jlj.kmp.inference.InferenceEvent
import com.jlj.kmp.inference.InferenceException
import com.jlj.kmp.inference.InferenceOptions
import com.jlj.kmp.inference.ModelRef
import com.jlj.kmp.inference.OnDeviceInference
import com.jlj.kmp.inference.Session
import com.jlj.kmp.inference.TextGeneration
import com.jlj.kmp.inference.demo.ui.ChatMessage
import com.jlj.kmp.inference.demo.ui.ChatRole
import com.jlj.kmp.inference.demo.ui.DemoMaxTokens
import com.jlj.kmp.inference.demo.ui.DemoUiState
import com.jlj.kmp.inference.demo.ui.RunStats
import java.util.concurrent.atomic.AtomicLong
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * @CreateDate: 2026/11/27
 * @Author: SoFarNoBug
 * @Description: Session 生命周期 + 聊天气泡 + 可读耗时/token 指标。
 */
class DemoViewModel(
    application: Application,
) : AndroidViewModel(application) {
    private val _unpacker = ModelAssetUnpacker(application.applicationContext)
    private var _session: Session? = null
    private var _runJob: Job? = null
    private val _nextMessageId = AtomicLong(1L)

    /** 会话级：解压/加载只发生一次，之后复用。 */
    private var _extractMs: Long? = null
    private var _loadMs: Long? = null

    private val _uiState = MutableStateFlow(DemoUiState())
    val uiState: StateFlow<DemoUiState> = _uiState.asStateFlow()

    fun onPromptChange(value: String) {
        _uiState.update { it.copy(prompt = value) }
    }

    fun onMaxTokensChange(value: Int) {
        if (value !in DemoMaxTokens.choices) return
        _uiState.update { it.copy(maxTokens = value) }
    }

    fun onDebugExpandedChange(expanded: Boolean) {
        _uiState.update { it.copy(debugExpanded = expanded) }
    }

    fun generate() {
        if (_uiState.value.busy) return
        val prompt = _uiState.value.prompt.trim()
        if (prompt.isEmpty()) return
        val maxTokens = _uiState.value.maxTokens
        val userId = _nextMessageId.getAndIncrement()
        val assistantId = _nextMessageId.getAndIncrement()
        _runJob?.cancel()
        _runJob = viewModelScope.launch {
            _uiState.update { state ->
                state.copy(
                    busy = true,
                    prompt = "",
                    lastError = null,
                    phase = "准备中",
                    streamingAssistantId = assistantId,
                    messages = state.messages + listOf(
                        ChatMessage(id = userId, role = ChatRole.User, text = prompt),
                        ChatMessage(id = assistantId, role = ChatRole.Assistant, text = ""),
                    ),
                    runStats = RunStats(
                        extractMs = _extractMs,
                        loadMs = _loadMs,
                        maxTokens = maxTokens,
                        note = if (_session == null) "首次会先解压并加载模型" else "复用已加载模型",
                    ),
                )
            }
            var firstTokenMs: Long? = null
            var promptTokens: Int? = null
            var genTokens: Int? = null
            try {
                val session = ensureSession()
                val runStart = System.nanoTime()
                _uiState.update {
                    it.copy(
                        phase = "生成中",
                        runStats = it.runStats.copy(
                            extractMs = _extractMs,
                            loadMs = _loadMs,
                            maxTokens = maxTokens,
                        ),
                    )
                }
                // 交给引擎套 ChatML 模板；多轮只把历史写进「用户文案」，避免手写模板乱码。
                val modelPrompt = buildHistoryUserPrompt(
                    messages = _uiState.value.messages,
                    streamingAssistantId = assistantId,
                )
                withContext(Dispatchers.Default) {
                    session.run(
                        TextGeneration(modelPrompt),
                        mapOf(InferenceOptions.MAX_TOKENS to maxTokens),
                    ).collect { event ->
                        when (event) {
                            is InferenceEvent.PartialText -> {
                                if (firstTokenMs == null) {
                                    firstTokenMs = elapsedMs(runStart)
                                }
                                withContext(Dispatchers.Main.immediate) {
                                    updateAssistantText(assistantId) { cur -> cur + event.delta }
                                    val chars = _uiState.value.messages
                                        .firstOrNull { msg -> msg.id == assistantId }
                                        ?.text?.length ?: 0
                                    _uiState.update { state ->
                                        state.copy(
                                            runStats = state.runStats.copy(
                                                firstTokenMs = firstTokenMs,
                                                outputChars = chars,
                                                totalMs = elapsedMs(runStart),
                                            ),
                                        )
                                    }
                                }
                            }
                            is InferenceEvent.FinalText -> {
                                withContext(Dispatchers.Main.immediate) {
                                    updateAssistantText(assistantId) { event.text }
                                }
                            }
                            is InferenceEvent.Progress -> {
                                parseStatsProgress(event.message)?.let { (p, g) ->
                                    promptTokens = p
                                    genTokens = g
                                }
                            }
                            is InferenceEvent.Error -> {
                                withContext(Dispatchers.Main.immediate) {
                                    _uiState.update {
                                        it.copy(lastError = humanError(event.code.name, event.message))
                                    }
                                }
                            }
                            else -> Unit
                        }
                    }
                }
                val totalMs = elapsedMs(runStart)
                val chars = _uiState.value.messages
                    .firstOrNull { msg -> msg.id == assistantId }
                    ?.text?.length ?: 0
                val tps = computeTokensPerSec(
                    genTokens = genTokens,
                    firstTokenMs = firstTokenMs,
                    totalMs = totalMs,
                )
                _uiState.update {
                    it.copy(
                        runStats = RunStats(
                            extractMs = _extractMs,
                            loadMs = _loadMs,
                            firstTokenMs = firstTokenMs,
                            totalMs = totalMs,
                            promptTokens = promptTokens,
                            genTokens = genTokens,
                            maxTokens = maxTokens,
                            outputChars = chars,
                            tokensPerSec = tps,
                            note = finishNote(firstTokenMs, genTokens, maxTokens),
                        ),
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: InferenceException) {
                _uiState.update {
                    it.copy(lastError = humanError(e.code.name, e.message))
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(lastError = e.message ?: "未知错误")
                }
            } finally {
                _uiState.update {
                    it.copy(busy = false, phase = "空闲", streamingAssistantId = null)
                }
            }
        }
    }

    fun stop() {
        _session?.stop()
        _uiState.update {
            it.copy(
                phase = "已请求停止",
                runStats = it.runStats.copy(note = "已请求停止，等待引擎收尾"),
            )
        }
    }

    override fun onCleared() {
        _runJob?.cancel()
        _session?.close()
        _session = null
        super.onCleared()
    }

    private suspend fun ensureSession(): Session {
        _session?.let { return it }
        val extractStart = System.nanoTime()
        _uiState.update { it.copy(phase = "解压模型") }
        val configPath = withContext(Dispatchers.IO) {
            _unpacker.ensureExtracted()
        }
        _extractMs = elapsedMs(extractStart)
        _uiState.update {
            it.copy(runStats = it.runStats.copy(extractMs = _extractMs))
        }

        val loadStart = System.nanoTime()
        _uiState.update { it.copy(phase = "加载模型") }
        val session = withContext(Dispatchers.IO) {
            OnDeviceInference.load(
                ModelRef(
                    path = configPath,
                    format = "mnn",
                    options = mapOf(InferenceOptions.MAX_TOKENS to _uiState.value.maxTokens),
                ),
            )
        }
        _loadMs = elapsedMs(loadStart)
        _uiState.update {
            it.copy(runStats = it.runStats.copy(extractMs = _extractMs, loadMs = _loadMs))
        }
        _session = session
        return session
    }

    private fun updateAssistantText(assistantId: Long, transform: (String) -> String) {
        _uiState.update { state ->
            state.copy(
                messages = state.messages.map { msg ->
                    if (msg.id == assistantId) {
                        msg.copy(text = transform(msg.text))
                    } else {
                        msg
                    }
                },
            )
        }
    }

    private fun parseStatsProgress(message: String?): Pair<Int, Int>? {
        if (message.isNullOrBlank() || !message.startsWith("stats ")) return null
        var promptTokens = 0
        var genTokens = 0
        message.removePrefix("stats ").split(' ').forEach { part ->
            val kv = part.split('=', limit = 2)
            if (kv.size != 2) return@forEach
            when (kv[0]) {
                "promptTokens" -> promptTokens = kv[1].toIntOrNull() ?: 0
                "genTokens" -> genTokens = kv[1].toIntOrNull() ?: 0
            }
        }
        return promptTokens to genTokens
    }

    private fun computeTokensPerSec(
        genTokens: Int?,
        firstTokenMs: Long?,
        totalMs: Long,
    ): Double? {
        val tokens = genTokens ?: return null
        if (tokens <= 0 || totalMs <= 0) return null
        val decodeMs = when {
            firstTokenMs != null && totalMs > firstTokenMs -> totalMs - firstTokenMs
            else -> totalMs
        }
        if (decodeMs <= 0) return null
        return tokens * 1000.0 / decodeMs.toDouble()
    }

    private fun finishNote(
        firstTokenMs: Long?,
        genTokens: Int?,
        maxTokens: Int,
    ): String {
        val hitLimit = genTokens != null && genTokens >= maxTokens
        return buildString {
            if (firstTokenMs == null) {
                append("本轮没有产出文字")
            } else {
                append("首字延迟越低越好；吞吐看生成阶段 tok/s")
            }
            if (hitLimit) {
                append(" · 已打满 maxTokens，回答可能被截断")
            }
        }
    }

    private fun humanError(code: String, message: String?): String {
        val detail = message?.takeIf { it.isNotBlank() } ?: "无详细信息"
        return "失败（$code）：$detail"
    }

    private fun elapsedMs(startNs: Long): Long =
        (System.nanoTime() - startNs) / 1_000_000L

    /**
     * 组装发给引擎的「单条用户内容」（引擎再套模板）。
     * 有历史时用中文角色标签拼接，跳过当前空的 assistant 气泡。
     */
    private fun buildHistoryUserPrompt(
        messages: List<ChatMessage>,
        streamingAssistantId: Long,
    ): String {
        val turns = messages.filter { msg ->
            msg.id != streamingAssistantId &&
                !(msg.role == ChatRole.Assistant && msg.text.isBlank())
        }
        if (turns.isEmpty()) return ""
        if (turns.size == 1 && turns[0].role == ChatRole.User) {
            return turns[0].text.trim()
        }
        val sb = StringBuilder()
        sb.appendLine("以下是到目前为止的对话，请结合上下文回答最后的用户问题。")
        sb.appendLine()
        turns.forEachIndexed { index, msg ->
            val label = when (msg.role) {
                ChatRole.User -> "用户"
                ChatRole.Assistant -> "助手"
            }
            val isLast = index == turns.lastIndex
            if (isLast && msg.role == ChatRole.User) {
                sb.appendLine("当前问题：")
                sb.append(msg.text.trim())
            } else {
                sb.append(label).append('：').append(msg.text.trim()).append('\n')
            }
        }
        return sb.toString().trim()
    }
}
