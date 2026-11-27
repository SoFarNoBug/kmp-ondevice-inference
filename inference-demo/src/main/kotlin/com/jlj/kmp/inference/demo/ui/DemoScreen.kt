package com.jlj.kmp.inference.demo.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jlj.kmp.inference.demo.DemoViewModel
import java.util.Locale

/**
 * @CreateDate: 2026/11/27
 * @Author: SoFarNoBug
 * @Description: 聊天式布局：顶栏避让状态栏、中间气泡列表、底栏输入、指标可折叠。
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DemoScreen(
    viewModel: DemoViewModel,
    modifier: Modifier = Modifier,
) {
    val state by viewModel.uiState.collectAsState()
    var maxTokensMenuOpen by remember { mutableStateOf(false) }
    val listState = rememberLazyListState()

    LaunchedEffect(state.messages.size, state.messages.lastOrNull()?.text) {
        if (state.messages.isNotEmpty()) {
            listState.animateScrollToItem(state.messages.lastIndex)
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            TopAppBar(
                modifier = Modifier.statusBarsPadding(),
                title = {
                    Column {
                        Text(
                            text = "MNN Chat",
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = state.phase,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                },
                actions = {
                    Box {
                        TextButton(
                            onClick = { maxTokensMenuOpen = true },
                            enabled = !state.busy,
                        ) {
                            Text("${state.maxTokens}")
                        }
                        DropdownMenu(
                            expanded = maxTokensMenuOpen,
                            onDismissRequest = { maxTokensMenuOpen = false },
                        ) {
                            DemoMaxTokens.choices.forEach { choice ->
                                DropdownMenuItem(
                                    text = { Text("$choice tokens") },
                                    onClick = {
                                        viewModel.onMaxTokensChange(choice)
                                        maxTokensMenuOpen = false
                                    },
                                )
                            }
                        }
                    }
                    TextButton(
                        onClick = {
                            viewModel.onDebugExpandedChange(!state.debugExpanded)
                        },
                    ) {
                        Text(if (state.debugExpanded) "指标 ▾" else "指标 ▸")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                ),
            )
        },
        bottomBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surface)
                    .navigationBarsPadding()
                    .imePadding(),
            ) {
                HorizontalDivider()
                AnimatedVisibility(visible = state.debugExpanded) {
                    MetricsPanel(
                        stats = state.runStats,
                        error = state.lastError,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 200.dp)
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                    )
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    OutlinedTextField(
                        value = state.prompt,
                        onValueChange = viewModel::onPromptChange,
                        modifier = Modifier.weight(1f),
                        placeholder = { Text("Message") },
                        minLines = 1,
                        maxLines = 5,
                        enabled = !state.busy,
                        shape = RoundedCornerShape(20.dp),
                    )
                    if (state.busy) {
                        FilledIconButton(
                            onClick = viewModel::stop,
                            modifier = Modifier.size(48.dp),
                        ) {
                            Text("■", fontSize = 14.sp)
                        }
                    } else {
                        FilledIconButton(
                            onClick = viewModel::generate,
                            enabled = state.prompt.isNotBlank(),
                            modifier = Modifier.size(48.dp),
                        ) {
                            Text("↑", fontSize = 18.sp)
                        }
                    }
                }
            }
        },
    ) { innerPadding ->
        if (state.messages.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "Ask the on-device model",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        } else {
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                items(
                    items = state.messages,
                    key = { it.id },
                ) { message ->
                    ChatBubble(
                        message = message,
                        streaming = message.id == state.streamingAssistantId,
                    )
                }
            }
        }
    }
}

@Composable
private fun ChatBubble(
    message: ChatMessage,
    streaming: Boolean,
    modifier: Modifier = Modifier,
) {
    val isUser = message.role == ChatRole.User
    val bubbleColor = if (isUser) {
        MaterialTheme.colorScheme.primaryContainer
    } else {
        MaterialTheme.colorScheme.surfaceVariant
    }
    val contentColor = if (isUser) {
        MaterialTheme.colorScheme.onPrimaryContainer
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant
    }
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start,
    ) {
        Surface(
            color = bubbleColor,
            contentColor = contentColor,
            shape = RoundedCornerShape(
                topStart = 18.dp,
                topEnd = 18.dp,
                bottomStart = if (isUser) 18.dp else 4.dp,
                bottomEnd = if (isUser) 4.dp else 18.dp,
            ),
            modifier = Modifier.widthIn(max = 320.dp),
        ) {
            Text(
                text = when {
                    message.text.isNotEmpty() -> message.text
                    streaming -> "…"
                    else -> "—"
                },
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                style = MaterialTheme.typography.bodyLarge,
            )
        }
    }
}

@Composable
private fun MetricsPanel(
    stats: RunStats,
    error: String?,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        error?.let { err ->
            Text(
                text = err,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall,
            )
        }
        MetricLine("解压模型", formatMs(stats.extractMs))
        MetricLine("加载模型", formatMs(stats.loadMs))
        MetricLine("首字延迟", formatMs(stats.firstTokenMs))
        MetricLine("整轮耗时", formatMs(stats.totalMs))
        MetricLine(
            "Prompt tokens",
            stats.promptTokens?.toString() ?: "—",
        )
        MetricLine(
            "生成 tokens",
            buildString {
                append(stats.genTokens?.toString() ?: "—")
                stats.maxTokens?.let { append(" / 上限 $it") }
            },
        )
        MetricLine("输出字数", stats.outputChars.toString())
        MetricLine(
            "生成吞吐",
            stats.tokensPerSec?.let {
                String.format(Locale.US, "%.1f tok/s", it)
            } ?: "—",
        )
        stats.note?.let { note ->
            Text(
                text = note,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun MetricLine(
    label: String,
    value: String,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall,
        )
    }
}

private fun formatMs(ms: Long?): String {
    if (ms == null) return "—"
    return if (ms >= 1000) {
        String.format(Locale.US, "%.2f s", ms / 1000.0)
    } else {
        "${ms} ms"
    }
}
