# Cursor 协作指南 · kmp-ondevice-inference

## 角色与 Skill

| 角色 | Rule | Skill |
| --- | --- | --- |
| Android / 通用 KMP | `kmp-dev-android.mdc` | `kmp-android-coding` |
| iOS | `kmp-dev-ios.mdc` | `kmp-ios-coding` |
| 鸿蒙 | `kmp-dev-ohos.mdc` | `kmp-ohos-coding` |
| Grill / 领域 | `grill-with-docs.mdc` | `grill-with-docs` + `grilling` + `domain-modeling` |

产品决策 ADR 预研在独立文档工作区；本仓编码以源码 + `docs/skill-references/**/ondevice_inference_api.md` 为准。

## 双闸

1. **编码前确认闸**：落盘前问 1/2；hook `coding-gate-ask.mjs`
2. **编码 Skill 硬闸**：改业务源码前须 Read `kmp-*-coding/SKILL.md`；hook `coding-skill-gate.mjs`

解锁：

```bash
node .cursor/hooks/gate-unlock.mjs on
node .cursor/hooks/skill-gate-unlock.mjs on
```

说明：`docs/context/coding-gate.md`、`docs/context/coding-skill-gate.md`。

## 模块可写根

- `inference-core/`、`inference-mnn/`、`inference-demo/`（Android Compose 样例）
- `inference-mnn-native/`（原生后置）
- `ohosInclude/`

## 非目标（预研）

- 不在本仓强制拷贝整套 ADR
- 不把 Demo UI 升格成产品契约；不做独立 `inference-kuikly`（有多宿主复用再抽）
- Demo 不等于聊天 SDK / 下载器
