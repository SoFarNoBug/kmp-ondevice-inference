# kmp-ondevice-inference

KMP **端侧本地推理运行时**：`load(ModelRef)` → `run(Task)` → `Flow<InferenceEvent>`。

预研交付：`inference-core`（契约）+ `inference-mnn`（MNN Provider，Android CPU 文本）。

可选样例 App：`:inference-demo`（单轮文本 + 调试面板；**不是**产品级聊天壳）。

## Maven（规划）

| Artifact | 坐标 |
| --- | --- |
| core | `io.github.sofarnobug:inference-core:0.1.0-SNAPSHOT` |
| mnn | `io.github.sofarnobug:inference-mnn:0.1.0-SNAPSHOT` |

Kotlin 包：`com.jlj.kmp.inference` / `com.jlj.kmp.inference.mnn`。

## 构建

```bash
./gradlew :inference-core:compileDebugKotlinAndroid
./gradlew :inference-mnn:compileDebugKotlinAndroid
./gradlew :inference-core:jvmTest
./gradlew :inference-mnn:printMnnNativeStatus
```

Windows / Linux：`kotlin.native.ignoreDisabledTargets=true`，iOS target 会 skip；本机只验 Android / jvm。

### iOS 冒烟（需 macOS + Kotlin/Native）

```bash
./gradlew :inference-core:compileKotlinIosArm64 :inference-mnn:compileKotlinIosArm64
# 或模拟器：
./gradlew :inference-core:compileKotlinIosSimulatorArm64 :inference-mnn:compileKotlinIosSimulatorArm64
```

`inference-mnn` 的 `iosMain` 为 stub：`load` → `LoadFailed`（预研不链 MNN）。

### Ohos 冒烟（需 KBA 工具链）

`ohosArm64Main` 为 LoadFailed stub；无 KBA 时不要声称已编过。

宿主 `settings.gradle.kts`（Kotlin 须带 `ohosArm64()` 的 KBA 发行版）：

```kotlin
includeBuild("../kmp-ondevice-inference/ohosInclude")
```

或在本仓用该 settings 作根（路径按本机调整）：

```bash
./gradlew -c ohosInclude/settings.gradle.kts \
  :inference-core:compileKotlinOhosArm64 \
  :inference-mnn:compileKotlinOhosArm64
```

### Android Demo（`:inference-demo`）

1. 按 [inference-mnn-native/README.md](inference-mnn-native/README.md) 放置 `libMNN.so` 与 `llm/llm.hpp`
2. 下载模型到 `.deps/models/MNN-Pocket-0.3B-MNN/`（含 `config.json` / `llm.mnn` / `llm.mnn.weight` 等）  
   例：`modelscope download --model MNN/MNN-Pocket-0.3B-MNN --local_dir .deps/models/MNN-Pocket-0.3B-MNN`
3. `./gradlew :inference-demo:installDebug`（`preBuild` 会把模型同步进 gitignore 的 `assets/mnn-model/`）

首次点 Generate 会解压 assets → `load` → `run`；之后 Session 保活。旋转不丢 Session；退出 `ViewModel` 时 `close`。

### Android 真链仪器测（可选）

1. 同上放置 prebuilt
2. 根目录 `local.properties`：`mnn.model.path=/data/local/tmp/mnn-model/config.json`（需自行 `adb push`）
3. `./gradlew :inference-mnn:assembleDebug :inference-mnn:connectedDebugAndroidTest`

无 prebuilt / 无模型时仪器测试 **skip**，普通编译仍应通过。

`ModelRef.path`：MNN LLM **`config.json`**（或模型目录）。

## 文档

- 工程目录：[docs/context/file-map.md](docs/context/file-map.md)
- 协作：[AGENTS.md](AGENTS.md)、[.cursor/agents-guide.md](.cursor/agents-guide.md)
- 产品 ADR / 定案：预研在独立文档工作区；本仓以源码与 L3 `ondevice_inference_api` 为准

## License

MIT · 见 [LICENSE](LICENSE)
