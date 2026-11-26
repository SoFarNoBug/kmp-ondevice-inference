# kmp-ondevice-inference

KMP **端侧本地推理运行时**：`load(ModelRef)` → `run(Task)` → `Flow<InferenceEvent>`。

预研交付：`inference-core`（契约）+ `inference-mnn`（MNN Provider）。公开 API 桩已按 Session / Provider 契约落地；真 MNN 原生绑定后置。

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
```

Ohos 使用 `ohosInclude/` composite（`build.ohos.gradle.kts`）。原生落点见 `inference-mnn-native/`（尚未交付）。

## 文档

- 工程目录：[docs/context/file-map.md](docs/context/file-map.md)
- 协作：[AGENTS.md](AGENTS.md)、[.cursor/agents-guide.md](.cursor/agents-guide.md)
- 产品 ADR / 定案：预研在独立文档工作区；本仓以源码与 L3 `ondevice_inference_api` 为准

## License

MIT · 见 [LICENSE](LICENSE)
