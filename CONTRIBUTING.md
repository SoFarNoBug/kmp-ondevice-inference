# Contributing · kmp-ondevice-inference

## 本地 sync

1. JDK 17+，Android SDK（compileSdk 与根工程对齐）；根目录可放本机 `local.properties`（已 gitignore）。
2. 根目录执行：

```bash
./gradlew :inference-core:compileDebugKotlinAndroid
./gradlew :inference-mnn:compileDebugKotlinAndroid
./gradlew :inference-core:jvmTest
```

3. iOS 目标需本机 Kotlin/Native 工具链；失败时可先忽略（`kotlin.native.ignoreDisabledTargets=true`）。
4. Ohos：用 `ohosInclude/` 作 `includeBuild`，模块走 `build.ohos.gradle.kts`（需 KBA 工具链）。

## 模块边界

| 路径 | 职责 |
| --- | --- |
| `inference-core/` | 契约、门面、SPI（无引擎二进制） |
| `inference-mnn/` | `MnnProvider` Kotlin 面 |
| `inference-mnn-native/` | 非 Gradle；MNN 原生后置 |
| `ohosInclude/` | Ohos composite 入口 |

禁止在 core 内按引擎分支；禁止把下载器/UI 写进运行时。

## 发布

Maven 坐标见 `gradle.properties`（`GROUP_ID` / `MAVEN_VERSION`）。Central 签名发布脚本后置。

## 文档

本仓目录树见 `docs/context/file-map.md`；公开 API 红线见 `docs/skill-references/kmp-*-coding/project/ondevice_inference_api.md`。
