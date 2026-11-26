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
├── inference-mnn/src/commonMain/kotlin/.../mnn/MnnProvider.kt
├── inference-mnn-native/         # native 后置
├── ohosInclude/
├── docs/context/ / skill-references/
└── .cursor/                      # kmp-*-coding 双闸
```

| 路径 | 说明 |
| --- | --- |
| `inference-core` | 公开契约 + 生命周期 |
| `inference-mnn` | MNN Provider 桩（未链原生） |
| `commonTest` | FakeProvider 生命周期单测 |
