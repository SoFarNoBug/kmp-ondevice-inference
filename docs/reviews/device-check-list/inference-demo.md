# 真机验证表 · inference-demo

- 关联审查：[`review-inference-demo.md`](../review-inference-demo.md)
- 包名：`com.jlj.kmp.inference.demo`
- 前置：prebuilt MNN + `.deps/models/MNN-Pocket-0.3B-MNN`；`./gradlew :inference-demo:installDebug`

| # | 步骤 | 期望 | 结果 |
| --- | --- | --- | --- |
| 1 | 冷启动打开 App | 进入单轮页；phase=Idle | 待勾 |
| 2 | 首次点 Generate（默认 Hello） | 调试面板依次出现 Extract / Load / Run；有 PartialText；最终 FinalText + Done；输出非空 | 待勾 |
| 3 | 再点 Generate（改一句 prompt） | **不再**出现 Extract/Load（或耗时可忽略）；仅 Run 事件 | 待勾 |
| 4 | 生成中点 Stop | 调试出现 `Cancelled`（或 Stop + Cancelled）；busy 结束；非 Error 冒充成功 | 待勾 |
| 5 | 旋转屏幕 | Session 仍在（再次 Generate 无完整 Load）；输出/调试状态合理保留 | 待勾 |
| 6 | 从最近任务划掉进程再进 | 需重新 Extract/Load（或按 marker 跳过解压但仍 Load） | 待勾 |
