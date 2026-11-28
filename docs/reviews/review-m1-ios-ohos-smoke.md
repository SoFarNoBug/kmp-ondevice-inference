# Review · M1 iOS / 鸿蒙冒烟

- Date: 2026-11-28
- 依据：Plan `m1_ios_ohos_smoke_a7a46e7d`（定案 #13 能编能链冒烟）
- 范围：`inference-mnn` ohos/iOS stub、`build.ohos.gradle.kts`、README/CONTRIBUTING/file-map、`docs/specs/m1-ios-ohos-smoke`
- 对照：L3 `ondevice_inference_api`（LoadFailed 时机）、非目标（不链 MNN 原生）
- 结论：**通过**（P0 无；代码侧满足冒烟骨架；**Mac `compileKotlinIosArm64` 验收仍待你本机跑**）

## 对照 Plan

| 项 | 状态 |
| --- | --- |
| iOS 三 target + iosMain stub | 已有；默认层级（未手写 dependsOn，changelog 已记偏差） |
| `ohosArm64Main` actual | 已加，镜像 iOS |
| `build.ohos` coroutines | 已对齐 |
| 文档 Mac / Ohos / Windows | 已更新 |
| Windows Android+jvm | 实现方已绿 |
| Mac iOS 编过 | **待你验收** |
| 非 Android 不静默空跑 | `isAvailable=false` → load 抛 `LoadFailed` |

## 发现

### P0

无。

### P1-mac-ios-compile — 开放（验收项，非代码缺陷）

- 标准：`./gradlew :inference-core:compileKotlinIosArm64 :inference-mnn:compileKotlinIosArm64` SUCCESS
- 处置：你在 Mac 跑通后在本报告勾「已闭环」，或回填设备/日期

### P2-load-message-android-biased — 已修

- 增加 `MnnNativeBridge.unavailableReason`（Android / iOS / Ohos 各 actual）
- `MnnProvider` / stub `open` 均走该文案

### P2-ohos-includebuild-howto-thin — 已修

- README / CONTRIBUTING 补 `includeBuild` 片段与 `compileKotlinOhosArm64` 命令

## 已对齐（无问题）

- expect/actual 签名与 ios stub 同构；`internal`
- `load` 期同步抛 `LoadFailed`（错误双轨：未开跑校验）
- Ohos 不进主 Gradle 发布图；`ohosInclude` 另图
- 未引入下载器 / Kuikly / 真链原生
- 未提交无关 `.gitkeep`

## 建议收口顺序

1. Mac 勾 P1-mac-ios-compile  
2. ~~P2~~ 已修
