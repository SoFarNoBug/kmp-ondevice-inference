# file-map · kmp-ondevice-inference

工程仓目录树 SoT。

```text
kmp-ondevice-inference/
├── AGENTS.md / README.md / CONTRIBUTING.md
├── inference-core/src/commonMain/kotlin/com/jlj/kmp/inference/
│   ├── OnDeviceInference.kt      # install / load / capability
│   ├── Provider.kt / Session.kt / EngineRun.kt / ControlledSession.kt
│   ├── ModelRef.kt / Capability.kt / ComputeBackend.kt
│   ├── Task.kt / TextGeneration / KvMode.kt
│   ├── InferenceEvent.kt / InferenceErrorCode.kt / InferenceException.kt
│   └── Options.kt                # numThreads / maxTokens
├── inference-mnn/
│   ├── commonMain/.../MnnProvider.kt / MnnNativeBridge (expect)
│   ├── androidMain/.../MnnJni.kt / MnnNativeBridge.android
│   ├── iosMain/.../MnnNativeBridge.ios.kt          # stub → LoadFailed
│   ├── ohosArm64Main/.../MnnNativeBridge.ohos.kt   # stub → LoadFailed（ohosInclude 图）
│   └── androidInstrumentedTest/.../MnnTextLoopTest.kt
├── inference-demo/               # Android Compose 样例 App（ADR 0010）
├── inference-mnn-native/android/ # CMake + JNI；prebuilt/ 本机放置
├── ohosInclude/                  # Ohos composite → build.ohos.gradle.kts
├── docs/context/ / skill-references/
└── .cursor/                      # kmp-*-coding 双闸
```

| 路径 | 说明 |
| --- | --- |
| `inference-core` | 公开契约 + 生命周期；android + jvm + ios×3；Ohos 另图 |
| `inference-mnn` | MNN Provider；Android 真链；iosMain / ohosArm64Main stub LoadFailed |
| `inference-demo` | Android Compose Demo；assets 模型由 Gradle 从 `.deps` 同步（gitignore） |
| `inference-mnn-native` | 薄 JNI + 预编译 MNN 落点（gitignore） |
| `ohosInclude` | KBA `includeBuild` 入口；模块 `build.ohos.gradle.kts` |
| `commonTest` | FakeProvider 生命周期单测 |
| `androidInstrumentedTest` | 有 prebuilt + `mnn.model.path` 才跑文本闭环 |
