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
