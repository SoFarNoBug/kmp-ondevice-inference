# changelog · inference-demo

## 2026-11-27

- 新增 `:inference-demo`（Compose 单轮 + 调试面板；ADR 0010）
- `preBuild` 从 `.deps/models/MNN-Pocket-0.3B-MNN` 同步 assets（gitignore）
- Application `install(MnnProvider)`；ViewModel 保活 Session / `onCleared` close

### fix · generate 只出一两字

- [FIX] `mnn_llm_session.cpp`：步进 `generate(1)` 时不再把 `MAX_TOKENS_FINISHED`/`NORMAL_FINISHED` 当成整段结束（对齐 MnnLlmChat）

### review 收口（`review-inference-demo.md`）

- [FIX] P1-swallow-cancellation：`CancellationException` rethrow
- [FIX] P2-lastError-stale：Generate 清空 `lastError`
- [FIX] P2-debug-unbounded：`debugLines` 保留最近 200 行
- [FIX] P2-docs-agents-guide-stale：更新 `.cursor/agents-guide.md`
- [FIX] P2-largeHeap-optional：Demo `android:largeHeap=true`
- 仍开：P1-device-verify（真机表待勾）

## 2026-11-28

- [DONE] P1-device-verify：**Android 真机闭环**（V2545A）
  - 仪器：`connectedDebugAndroidTest` 2/2
  - Demo 真机表：[`docs/reviews/device-check-list/inference-demo.md`](../../reviews/device-check-list/inference-demo.md) 全勾
  - 文本环真机表：[`docs/reviews/device-check-list/android-mnn-text-loop.md`](../../reviews/device-check-list/android-mnn-text-loop.md) 已填通过
- [FIX] 流式 `<eop>` 过滤 + UTF-8 拼包（防 `NewStringUTF` 崩）
- [FIX] 多轮改回引擎模板 + 历史拼进用户文案（消除 `**` 刷屏）
- [FEAT] 聊天式 UI、maxTokens 下拉、可读指标面板（耗时 / token / tok/s）
