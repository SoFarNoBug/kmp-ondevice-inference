# kmp-ondevice-inference · AI 协作路由

## 项目概况

- 产品：**KMP On-Device Inference**（端侧本地推理运行时）
- 仓库：本工程根目录
- 模块：`:inference-core` / `:inference-mnn` / `:inference-demo`（Android Compose 样例）；原生占位 `inference-mnn-native/`
- 包名：`com.jlj.kmp.inference*`；Demo `com.jlj.kmp.inference.demo`
- 产品决策与 ADR：预研阶段在独立文档工作区维护；本仓以代码与 [docs/context/](docs/context/) 为准，后续可迁入本仓 `docs/`
- 产品名**不绑定**单一 UI 框架；可选宿主适配包后置

## 接手阅读顺序

1. 本文件
2. [README.md](README.md)
3. [docs/context/file-map.md](docs/context/file-map.md)
4. 公开 API：`inference-core` 包 `com.jlj.kmp.inference`
5. Cursor：[.cursor/agents-guide.md](.cursor/agents-guide.md)

## 硬规则（摘录）

1. 身份是推理运行时，不是聊天专用 SDK。
2. 显式 `install(Provider)`；禁止 classpath 静默选引擎。
3. 预研交付 core + mnn；ORT / llama.cpp 仅契约预留。
4. 改公开契约先对齐 ADR / 定案，再改工程代码。

## Cursor 配置（本仓）

- Rules / Skills / Hooks：`.cursor/`
- 规范素材：`docs/skill-references/`
- 编码前确认闸：`.cursor/rules/coding-confirm-gate.mdc` + `node .cursor/hooks/gate-unlock.mjs`
- 编码 Skill 硬闸：须 Read `kmp-android-coding` / `kmp-ios-coding` / `kmp-ohos-coding` 的 `SKILL.md`
