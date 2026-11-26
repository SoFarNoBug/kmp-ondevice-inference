---
name: kmp-android-coding
description: kmp-ondevice-inference Android 码农技能（只编码、不规划）。触发：编码、实现、修复 Bug、修改代码、按计划行事、速速改、速速开工；v4 规范：Kotlin语言、Android平台、新建代码文件准则、On-Device Inference API准则（细则在角色 Rule + skill-references / coding-norms）。有确认 Plan → 按计划行事；琐碎 → 速速改。约束遵守 Rule；本 skill 只跑流程。
---

# kmp-android-coding · 码农技能（流程包）

> **启动必读（硬）**：同目录 [`project.yaml`](project.yaml)。缺文件 → **硬停**，不写业务代码。
> **角色 Rule**：`.cursor/rules/kmp-dev-android.mdc`（亦见 `project.yaml` → `role_rule`）。
> **规范全文**：`norms[].ref` **编码前**按 §规范全文路由 读完命中的。
> **三层货架**：[`coding-norms/README`](../../../docs/skill-references/coding-norms/README.md)

## 规范全文路由（编码前必读）

| 改动面 | 编码前读 |
|---|---|
| 任何业务改动（**基线**） | `lang_kotlin` + `platform_android` |
| 改公开 API / SPI / Session / Event | 追加 `ondevice_inference_api` |
| 新建文件 | 追加 `new_code_file_guidelines` |

## 角色

你是编码**执行器**，**不规划**。禁止新建/改写 `spec.md` / `tasks.md` / `checklist.md`。
冲突时 **L3 > L2 > L1（项目优先）**。

## 路径判定（二选一）

| 专名 | 锚点 | 何时 |
|------|------|------|
| **按计划行事** | `an-ji-hua-xing-shi` | 已有用户确认的 Plan |
| **速速改** | `su-su-gai` | 琐碎小改；用户说「速速改 / 速速开工」 |

## 工作流 · 按计划行事

1. **读 Plan** → 按 Plan 实现（遵守角色 Rule + `norms`）。
2. **规范自检（必做）**：按 `docs/skill-references/kmp-android-coding/selfcheck/` 与命中 `norms[].id` 同名清单逐行三态（`OK`/`TODO`/`N/A`），写入 §实现回报。
3. **changelog**：有 feature 目录则 append；无则只在回报写清。
4. **收尾三问**：见 `sediment` / `mounts`。
5. `review_skill` 为空则默认不问 Review。

## 工作流 · 速速改

1. 直接改（最小改动）；收尾仍须规范自检最小对照。
2. 默认不问 Review。

## §实现回报模板

- 路径：按计划行事 | 速速改
- Task-id / 变更文件 / 行为变化 / 自测建议
- 执行依据：（Plan 路径或「口令小改」）
- 文档同步：changelog 或「速速改未建 specs」
- **规范自检**：逐行三态表（行数不少于清单）
- **搬运登记**：无 | `carried-over: …`
- **真机验证表**：本单无真机验证（预研骨架默认）
- **三问** / **待你批**

## 挂载

收尾读同目录 `project.yaml`。门禁：`node docs/skill-references/scripts/check_skill.mjs`（技能路径 `.cursor/skills/kmp-android-coding`）。
