---
name: kmp-ohos-coding
description: kmp-ondevice-inference 鸿蒙码农技能（只编码、不规划）。触发：鸿蒙/Ohos/ArkTS/ETS/NAPI 编码、实现、修复 Bug、按计划行事、速速改；v5 规范：Kotlin/ArkTS、鸿蒙平台、新建代码文件准则、On-Device Inference API准则。有确认 Plan → 按计划行事；琐碎 → 速速改。
---

# kmp-ohos-coding · 码农技能（流程包）

> **启动必读**：同目录 [`project.yaml`](project.yaml)。角色 Rule：`.cursor/rules/kmp-dev-ohos.mdc`。

## 规范全文路由

| 改动面 | 编码前读 |
|---|---|
| 任何业务改动（基线） | `lang_kotlin` + `platform_ohos` |
| 触及 ArkTS / NAPI / C/C++ | 追加对应 `lang_*` |
| 改公开 API / SPI | 追加 `ondevice_inference_api` |
| 新建文件 | 追加 `new_code_file_guidelines` |

## 路径

**按计划行事** / **速速改** — 流程同 `kmp-android-coding`（自检目录换 `kmp-ohos-coding/selfcheck/`）。Ohos 构建入口：`ohosInclude/` + `build.ohos.gradle.kts`。

## §实现回报

同 android skill 模板；自检清单根：`docs/skill-references/kmp-ohos-coding/selfcheck/`。
