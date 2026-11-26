# 编码 Skill 硬闸（Cursor）

拦「未 Read 码农 SKILL 就改业务源码」。与确认闸独立。

## 武装方式

1. 本会话 Read `.cursor/skills/kmp-android-coding` / `kmp-ios-coding` / `kmp-ohos-coding` 的 `SKILL.md`
2. 用户说「速速改 / 跳过 skill」
3. `node .cursor/hooks/skill-gate-unlock.mjs on`
4. `CODING_SKILL_GATE=off` 或 `.cursor/hooks/.skill-gate-off`

## 拦截扩展名

`.kt` `.java` `.kts` `.ets` `.c` `.cpp` `.h` `.hpp` `.swift` `.m` `.mm`

文档与 `.cursor/skills|rules|hooks` 自身免拦。

## 注意

确认闸解锁 **不等于** Skill 闸武装；Implement Plan 仍须先 Read 对应 `kmp-*-coding/SKILL.md`。
