# skill-references 契约（本仓）

本目录是仓内公共素材包（无 `SKILL.md`），供 Cursor 业务 skill 共用。

- **壳**：`scripts/check_skill.mjs`、`templates/sediment_process.md`、本 SCHEMA、[`AUTHORING.md`](AUTHORING.md)
- **业务内容**：`kmp-android-coding/`、`kmp-ios-coding/`、`kmp-ohos-coding/`
- **L1/L2 货架**：[`coding-norms/`](coding-norms/README.md)

## 门禁示例

```bash
node docs/skill-references/scripts/check_skill.mjs .cursor/skills/kmp-android-coding
```

本仓宿主为 **Cursor**（`.cursor/`）。

## project.yaml（要点）

路径相对**业务 skill 目录**。`content_root` 须与 `version_file` 同目录。`sediment: on` 时 `sediment_process` 与 `backlog` 必须存在。详见各 `kmp-*-coding/project.yaml`。
