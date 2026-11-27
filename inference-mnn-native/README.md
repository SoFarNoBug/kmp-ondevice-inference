# inference-mnn-native

非 Gradle 模块：Android 薄 JNI（`libinference_mnn_jni.so`）+ **预编译 MNN** 落点。

本仓**不编译 MNN 本体**；开发者自备 LLM 可用的 `.so` 与头文件。

## 目录

```text
android/
├── CMakeLists.txt          # 仅编 JNI，IMPORTED 链接 prebuilt
├── src/                    # mnn_llm_session / mnn_llm_jni
└── prebuilt/               # 大文件 gitignore；保留 .gitkeep
    ├── include/            # 至少 llm/llm.hpp（及 MNN 依赖头）
    └── jniLibs/
        └── arm64-v8a/      # libMNN.so（及 Express 等同伴 .so）
```

预研最低 ABI：**arm64-v8a**。

## 放置预编译产物

1. 按 [MNN transformers / Android MnnLlmChat](https://github.com/alibaba/MNN) 构建或拷贝官方 Android LLM 产物。
2. 头文件拷到 `android/prebuilt/include/`，使存在：
   - `llm/llm.hpp`
   - 其 `#include` 所需的 MNN / Express 头（通常整棵 `include` 树）
3. 库文件拷到 `android/prebuilt/jniLibs/arm64-v8a/`：
   - **必需**：`libMNN.so`
   - 按你的构建产物追加：`libMNN_Express.so` 等（CMake 会按存在与否可选链接）
4. 校验：

```powershell
pwsh ./scripts/check-prebuilt.ps1
```

## 模型路径

`ModelRef.path` 指向 MNN LLM **`config.json`**（或含该文件的模型目录；Kotlin 侧会解析）。

在仓库根 `local.properties` 增加（已 gitignore）：

```properties
mnn.model.path=D:/models/your-mnn-llm/config.json
```

## Gradle

`:inference-mnn` 在检测到 `prebuilt/include/llm/llm.hpp` **且** `prebuilt/jniLibs/arm64-v8a/libMNN.so` 时启用 `externalNativeBuild`；否则跳过原生编译，Kotlin 桥报告 native 不可用（仪器测试 skip）。

```bash
./gradlew :inference-mnn:printMnnNativeStatus
./gradlew :inference-mnn:assembleDebug
./gradlew :inference-mnn:connectedDebugAndroidTest
```
