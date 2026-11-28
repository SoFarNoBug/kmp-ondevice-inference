# Review · android-mnn-text-loop

- Date: 2026-11-27
- 依据：Plan `android_mnn_text_loop_fd32a769`（Android 真链 MNN → 文本 load/run）
- 范围：`inference-mnn` / `inference-mnn-native` 及文档；对照 ADR 0007/0008 错误时机与 L3 `ondevice_inference_api`
- 结论：**有条件通过 → 真机/仪器已闭环**（原 P0/P1 代码与验证均已收口；见下方「收口」）

## P0

### P0-crash close 进行中释放原生句柄（UAF） — 已修

- 原问题：`close` 立即 `release` 与 IO 上 `nativeGenerate` 并发
- 收口：`MnnProvider` 用 `nativeGate` Mutex 串行 generate / release；`onClosed` 先 `requestStop` 再 `withLock { release }`
- 真机：Demo 退出 / `onCleared` 路径未再复现该 UAF 崩

## P1

### P1-device-verify 真机/仪器闭环 — 已闭环

- 仪器：`connectedDebugAndroidTest` 文本闭环 + stop→Cancelled **2/2 PASSED**
- 真机表：[`device-check-list/android-mnn-text-loop.md`](device-check-list/android-mnn-text-loop.md) · 设备 V2545A · 2026-11-27～28
- Demo 联调表：[`device-check-list/inference-demo.md`](device-check-list/inference-demo.md)

### P1-concurrency Channel trySend / async — 已修

- `Channel.UNLIMITED` + `set_config` 强制 `async:false`

## P2

### P2-finaltext-from-deltas

- 仍由 Partial 拼接 FinalText；预研可接受
- 处置：可选（引擎终稿若可得再对齐）

### P2-native-default-cap-512

- `max_new_tokens<=0` 时 native limit=512；Kotlin 侧会传正数
- 处置：可选

## 规范候选观察

无。

## 真机

`P1-device-verify` **已闭环** → [`device-check-list/android-mnn-text-loop.md`](device-check-list/android-mnn-text-loop.md)

## 待补桶

无。

## 对照 Plan

| 项 | 状态 |
| --- | --- |
| 预编译 jniLibs + 薄 JNI | 已落地 |
| expect/actual Bridge + MnnProvider EngineRun | 已落地 |
| androidInstrumentedTest skip 缺资源 | 已落地 |
| 文档 / gitignore | 已落地 |
| 验收：真跑仪器通过 | **已通过**（P1-device-verify 闭环） |
| close 生命周期安全 | **已满足**（P0-crash 已修） |

## changelog

无独立 feature `docs/specs/android-mnn-text-loop/changelog.md`；Demo 侧见 `docs/specs/inference-demo/changelog.md`。
