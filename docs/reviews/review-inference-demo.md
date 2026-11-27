# Review · inference-demo（ADR 0010）

- Date: 2026-11-27
- Scope: `:inference-demo`（Compose Demo + assets 同步 + 文档）
- 结论：**有条件通过**（P0 无；代码侧 P1/P2 已由码农收口，**仅剩 P1-device-verify**）
- 收口记录：2026-11-27 changelog `docs/specs/inference-demo/changelog.md`

## 对照

- ADR 0010 / 审讯锁定：单轮+调试面板、assets+gitignore+Gradle 同步、Generate 串行解压/load/run、Session ViewModel 保活、Stop、`onCleared` close
- 规范：`platform_android`（线程）、`ondevice_inference_api`（install / Cancelled / 冷流）
- 编译：`:inference-demo:assembleDebug` 已通过（约 188MB APK）；本机当时无设备，`installDebug` 未跑

## 发现

### P1-swallow-cancellation

- 文件：`DemoViewModel.kt` `generate()` 的 `catch (e: Exception)`
- 问题：协程 `CancellationException`（`onCleared` 取消 `_runJob`，或将来主动 cancel collect）会被当成业务 Error 写入调试面板 / `lastError`，并吞掉取消，破坏结构化并发约定。
- 期望：`catch (e: CancellationException) { throw e }`（或等价 `ensureActive`），取消路径不记为 `Error`。
- 备注：UI「停止」走 `session.stop()` → 事件 `Cancelled` → Flow 正常结束，**不**依赖本 catch；本项主要伤进程/ViewModel 销毁与误 cancel。

### P1-device-verify

- 验收未在真机勾完：Generate 流式、Stop→`Cancelled`、旋转保活 Session、退出释放。
- 可执行表：[`device-check-list/inference-demo.md`](device-check-list/inference-demo.md)

### P2-lastError-stale

- 新一轮 Generate 清空了 `outputText`，未清空 `lastError`，旧错误可能残留显示。

### P2-debug-unbounded

- 每个 `PartialText` 都往 `debugLines` 追加；token 多时列表与重组成本上升。Demo 可接受，建议封顶（如保留最近 N 行）或折叠 Partial 计数。

### P2-docs-agents-guide-stale

- `.cursor/agents-guide.md` 仍写「不做 Demo App」；与已交付 `:inference-demo` / ADR 0010 矛盾（README/AGENTS/file-map 已更新）。

### P2-largeHeap-optional

- 解压 ~171MB + 模型常驻，低内存机可能吃紧；可考虑 `android:largeHeap="true"`（仅 Demo）。

## 已对齐（无问题）

- 显式 `OnDeviceInference.install(MnnProvider())`（Application）
- Extract → `ModelRef(config.json)` → load/run；事件切主线程改 UI
- Session 在 `AndroidViewModel`；`onCleared` → close
- `syncMnnModelAssets` + assets gitignore + `.gitkeep`
- Stop → `session.stop()`（库侧会发 `Cancelled`）
- 未把下载器/聊天壳/Kuikly 写进 core

## 建议收口顺序

1. 修 P1-swallow-cancellation  
2. 真机勾 P1-device-verify  
3. 顺手 P2（lastError / agents-guide）按需
