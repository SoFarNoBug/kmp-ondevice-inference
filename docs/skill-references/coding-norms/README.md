# 编码规范三层货架（本仓）

> **L1 语言级 / L2 平台级** 全文在 [`base/`](base/)；**L3 项目级** 在各 `kmp-*-coding/project/`。

## 冲突优先级

**L3 > L2 > L1（项目优先）**

## 本仓启用的 L1 / L2

| layer | 文件 | norms id |
| --- | --- | --- |
| L1 | [`base/lang_kotlin.md`](base/lang_kotlin.md) | `lang_kotlin` |
| L1 | [`base/lang_swift.md`](base/lang_swift.md) | `lang_swift`（iOS skill） |
| L1 | [`base/lang_objc.md`](base/lang_objc.md) | `lang_objc`（按需） |
| L1 | [`base/lang_arkts.md`](base/lang_arkts.md) | `lang_arkts`（Ohos skill） |
| L1 | [`base/lang_c.md`](base/lang_c.md) / [`lang_cpp.md`](base/lang_cpp.md) | 原生按需 |
| L2 | [`base/platform_android.md`](base/platform_android.md) | `platform_android` |
| L2 | [`base/platform_ios.md`](base/platform_ios.md) | `platform_ios` |
| L2 | [`base/platform_ohos.md`](base/platform_ohos.md) | `platform_ohos` |

## 本仓 L3

| skill | L3 |
| --- | --- |
| `kmp-android-coding` | `ondevice_inference_api`、`new_code_file_guidelines` |
| `kmp-ios-coding` / `kmp-ohos-coding` | 同上（端侧副本） |

挂载见各 `.cursor/skills/kmp-*-coding/project.yaml`。
