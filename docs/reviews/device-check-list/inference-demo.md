# 真机验证表 · inference-demo

- 关联审查：[`review-inference-demo.md`](../review-inference-demo.md)
- 包名：`com.jlj.kmp.inference.demo`
- 前置：prebuilt MNN + `.deps/models/MNN-Pocket-0.3B-MNN`；`./gradlew :inference-demo:installDebug`
- 执行：2026-11-27～28 · 设备 **V2545A**（`10AG720SDK002K5`）· 结论 **通过（闭环）**

| # | 步骤 | 期望 | 结果 |
| --- | --- | --- | --- |
| 1 | 冷启动打开 App | 进入 Demo 页；phase=空闲/Idle | 通过 |
| 2 | 首次点 Generate | Extract / Load / Run；流式输出；终稿非空 | 通过 |
| 3 | 再点 Generate（改 prompt / 多轮） | 复用 Session（无完整再解压）；可继续对话 | 通过 |
| 4 | 生成中点 Stop | 停止收尾；busy 结束；非 Error 冒充成功 | 通过 |
| 5 | 旋转屏幕 | Session 保活；再次 Generate 无完整 Load | 通过 |
| 6 | 从最近任务划掉进程再进 | 需重新 Extract/Load（或 marker 跳过解压仍 Load） | 通过 |

## 备注

- 过程中已修：步进假结束、`<eop>` 露脸、UTF-8 `NewStringUTF` 崩、手写 ChatML 导致 `**` 刷屏；现用引擎模板 + 历史拼进用户文案。
- Demo 已进化为聊天式 UI + 可读指标面板（耗时 / token / tok/s）。
