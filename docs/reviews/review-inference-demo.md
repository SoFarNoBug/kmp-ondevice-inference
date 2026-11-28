# Review · inference-demo（ADR 0010）

- Date: 2026-11-27
- Scope: `:inference-demo`（Compose Demo + assets 同步 + 文档）
- 结论：**通过**（P0 无；代码侧 P1/P2 已收口；**P1-device-verify 已于 2026-11-28 真机闭环**）
- 收口记录：`docs/specs/inference-demo/changelog.md`

## 对照

- ADR 0010 / 审讯锁定：单轮+调试面板 → 已演进为聊天式 UI + 指标面板；assets+gitignore+Gradle 同步、Generate 串行解压/load/run、Session ViewModel 保活、Stop、`onCleared` close
- 规范：`platform_android`（线程）、`ondevice_inference_api`（install / Cancelled / 冷流）
- 编译 / 安装：`:inference-demo:installDebug` 已在 **V2545A** 多次成功

## 发现

### P1-swallow-cancellation — 已修

- `DemoViewModel`：`CancellationException` rethrow

### P1-device-verify — 已闭环

- 真机表全部勾过：[`device-check-list/inference-demo.md`](device-check-list/inference-demo.md)
- 设备：V2545A · 2026-11-27～28

### P2-lastError-stale — 已修

- Generate 清空 `lastError`

### P2-debug-unbounded — 已修 / 演进

- 原 `debugLines` 封顶 200；现以可读 **指标面板**（耗时 / token / tok/s）为主

### P2-docs-agents-guide-stale — 已修

- `.cursor/agents-guide.md` 已对齐 Demo 交付

### P2-largeHeap-optional — 已修

- Demo `android:largeHeap=true`

## 已对齐（无问题）

- 显式 `OnDeviceInference.install(MnnProvider())`（Application）
- Extract → `ModelRef(config.json)` → load/run；事件切主线程改 UI
- Session 在 `AndroidViewModel`；`onCleared` → close
- `syncMnnModelAssets` + assets gitignore + `.gitkeep`
- Stop → `session.stop()`（库侧会发 `Cancelled`）
- 多轮：历史拼进用户文案 + 引擎 `use_template`（避免手写 ChatML 乱码）
- 未把下载器/聊天壳/Kuikly 写进 core

## 建议收口顺序

1. ~~修 P1-swallow-cancellation~~ 已完成  
2. ~~真机勾 P1-device-verify~~ 已完成  
3. ~~P2~~ 已完成 / 按需演进 UI
