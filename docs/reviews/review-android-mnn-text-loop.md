# Review · android-mnn-text-loop

- Date: 2026-11-27
- 依据：Plan `android_mnn_text_loop_fd32a769`（Android 真链 MNN → 文本 load/run）
- 范围：`inference-mnn` / `inference-mnn-native` 及文档；对照 ADR 0007/0008 错误时机与 L3 `ondevice_inference_api`
- 结论：**打回**（开放 P0 ≥ 1）

## P0

### P0-crash close 进行中释放原生句柄（UAF）
- 证据：
  - `ControlledSession.close()`：`stop()` → `activeJob?.cancel()` → **立即** `onClosed()`（[`ControlledSession.kt`](../../inference-core/src/commonMain/kotlin/com/jlj/kmp/inference/ControlledSession.kt)）
  - `MnnProvider`：`onClosed = { MnnNativeBridge.release(handle) }`（[`MnnProvider.kt`](../../inference-mnn/src/commonMain/kotlin/com/jlj/kmp/inference/mnn/MnnProvider.kt)）
  - `mnnEngineRun` 在 `Dispatchers.IO` 阻塞跑 `nativeGenerate`；`release` → `Llm::destroy` 与 generate 循环并发
- 影响：契约允许进行中 `close`（先 stop 再释放）；当前未 join IO/native 即 destroy → 可达 use-after-free / Native crash
- 处置：**必修** — `close`/`onClosed` 须在 native generate 退出后再 release（或 native 侧持有共享所有权 + 停稳再 destroy）

## P1

### P1-device-verify 真机/仪器闭环未在审查中跑通
- 证据：本机 `mnnPrebuiltReady=false`；Plan 验收标准 1 要求 prebuilt + `mnn.model.path` 后仪器测试通过
- 影响：文本流式闭环、stop→Cancelled 无法在代码审查中证伪/证实
- 处置：必修放行条件；可执行档 → [`device-check-list/android-mnn-text-loop.md`](device-check-list/android-mnn-text-loop.md)
- 代码审不了：真实 `PartialText` 粒度、`FinalText` 内容、stop 时序、`.so` 链接与机型 ABI

### P1-concurrency Channel trySend 丢 delta / JNI 线程假设
- 证据：
  - `deltas.trySend(delta)` 忽略失败（[`MnnProvider.kt`](../../inference-mnn/src/commonMain/kotlin/com/jlj/kmp/inference/mnn/MnnProvider.kt)）→ 背压时 FinalText 少字
  - 未显式 `set_config({"async":false})`；若 MNN 默认 async 且在非 JNI 附着线程写 ostream，当前 `JNIEnv*` 用法不安全
- 影响：流式完整性与潜在 JNI 崩（次于上条 UAF，但同属并发面）
- 处置：建议 — 有界阻塞送入或 UNLIMITED + 明确背压策略；config 强制 `async:false`（或 AttachCurrentThread）

## P2

### P2-finaltext-from-deltas
- 证据：`FinalText(full.toString())` 由 Partial 拼接；未读引擎 `generate_str` / context
- 影响：预研允许「拼接≡Final 不保证」，但权威终稿更应用引擎侧终稿（若可得）
- 处置：可选

### P2-native-default-cap-512
- 证据：`mnn_llm_session.cpp` 在 `max_new_tokens<=0` 时 limit=512
- 影响：Kotlin 侧默认会传正数；仅防御分支
- 处置：可选

## 规范候选观察

无。

## 真机

有 `P1-device-verify` → [`device-check-list/android-mnn-text-loop.md`](device-check-list/android-mnn-text-loop.md)

## 待补桶

无。

## 对照 Plan

| 项 | 状态 |
| --- | --- |
| 预编译 jniLibs + 薄 JNI | 已落地（`prebuilt/jniLibs/arm64-v8a`） |
| expect/actual Bridge + MnnProvider EngineRun | 已落地 |
| androidInstrumentedTest skip 缺资源 | 已落地 |
| 文档 / gitignore | 已落地 |
| 验收：真跑仪器通过 | **未在本环境验证**（P1-device-verify） |
| close 生命周期安全 | **未满足**（P0-crash） |

## changelog

无 feature `docs/specs/<name>/changelog.md` 目录 → 不记 `P1-changelog-missing`。
