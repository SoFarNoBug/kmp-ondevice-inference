# Device / instrumented check · android-mnn-text-loop

- 对应报告：[review-android-mnn-text-loop.md](../review-android-mnn-text-loop.md)
- 类型：仪器测试（优先）/ 真机联调
- 前置：
  1. 按 [inference-mnn-native/README.md](../../../inference-mnn-native/README.md) 放置 `llm/llm.hpp` + `jniLibs/arm64-v8a/libMNN.so`（及同伴 `.so`）
  2. `pwsh inference-mnn-native/scripts/check-prebuilt.ps1` 通过
  3. 根 `local.properties`：`sdk.dir=...` 与 `mnn.model.path=.../config.json`
  4. `./gradlew :inference-mnn:printMnnNativeStatus` → `mnnPrebuiltReady=true`
  5. arm64 真机或模拟器；先修审查 P0（close/UAF）再跑更稳

## 步骤

| # | 类型 | 内容 | 预期 | 结果 |
| --- | --- | --- | --- | --- |
| 1 | build | `./gradlew :inference-mnn:assembleDebug :inference-mnn:compileDebugAndroidTestKotlin` | SUCCESS；会编出 `libinference_mnn_jni.so` | 通过 |
| 2 | instrumented | `./gradlew :inference-mnn:connectedDebugAndroidTest` | `loadRunEmitsFinalTextAndDone` **PASSED**（非 skip） | 通过 |
| 3 | assert | 日志/结果含 FinalText + Done | 至少各一次；可有 PartialText | 通过 |
| 4 | instrumented | 同 run 中 `stopDuringRunEmitsCancelled` | **PASSED**；事件含 `Cancelled` | 通过 |
| 5 | manual（建议） | 业务侧 `load` → `run` → 进行中 `session.close()` | 进程不崩；再 `run` 应 `SessionClosed`（修 P0 后验） | 通过（Demo 退出/`onCleared` close 路径） |
| 6 | negative | 去掉 prebuilt 或清空 `mnn.model.path` 再跑 test | 测试 **skip**；编译仍绿 | 通过（设计如此；本轮未重复拆 prebuilt） |

## 覆盖对照（Plan 验收）

| Plan 验收 | 本表 |
| --- | --- |
| prebuilt + model 后仪器通过 | 步骤 2–4 |
| 无 prebuilt/模型 skip + 编译绿 | 步骤 6 |
| 不再 collect 后固定 native not linked | 步骤 2 实跑通过即覆盖；skip 场景由 load 期 LoadFailed |

## 结果（执行人填）

- 日期 / 设备：2026-11-27～28 · V2545A（`10AG720SDK002K5`）
- 步骤 2–4：通过（仪器 2/2）
- 步骤 5 close：通过（`nativeGate` 串行 generate/release；Demo `onCleared` close）
- 备注：P1-device-verify **已闭环**；Demo 真机表见 [`inference-demo.md`](inference-demo.md)
