doc_version: 20261126_2
layer: L3

# On-Device Inference API 准则（L3）

> 本文件为工程仓公开 API 编码红线摘要（对齐 ADR 0007–0009 定案）。
> 实现落点：`OnDeviceInference` / `Provider` / `Session` / `ControlledSession` + `EngineRun`；`MnnProvider`（Android 真链 JNI，其它端 LoadFailed）。

**级别**：核心规范（强制）。

## 规则

1. **门面**：`OnDeviceInference.install(Provider)` / `suspend load(ModelRef): Session` / 可查 `capability`；未 install → 失败（`NotInstalled`）。
2. **禁止** classpath 静默选引擎；每引擎一 Provider 包（预研 `inference-mnn`）。
3. **`run`**：返回冷 `Flow<InferenceEvent>`；`collect` 才开跑；同 Flow 单活跃 collect；进行中再 `run` → 同步抛 `AlreadyRunning`。
4. **中止**：独立事件 `Cancelled`（≠ `Error`）；取消 collect ≡ `stop`（停引擎）；`stop()` 在仍 collect 时可发出 `Cancelled`；`stop`/`close` 幂等。
5. **文本成功路径**：`PartialText*` → `FinalText` → `Done`；`FinalText` 为权威终稿。
6. **错误时机**：未开跑校验 → `load`/`run` 同步抛；已开跑 → `Error`/`Cancelled` 事件（见 ADR 0008）。
7. **core 不含**引擎二进制、下载器、业务 UI、隐式聊天记忆。
8. **KV**：契约可留（`KvMode`）；预研可 `kvCacheReuse=false`；Append 实现后置。


## 自检

- 新 API 是否泄漏引擎私有类型？
- 是否把中止塞进 `Error`？
- 是否在 core 写引擎分支？
