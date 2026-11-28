# changelog · M1 iOS / 鸿蒙冒烟

## 2026-11-28

- [FEAT] 保留三 iOS target；`iosMain` 走 Kotlin 默认层级（避免与 `applyDefaultHierarchyTemplate` 冲突）
- [FEAT] `inference-mnn` 新增 `ohosArm64Main` `MnnNativeBridge` stub（LoadFailed）
- [DOCS] README / CONTRIBUTING / file-map：Mac iOS 与 Ohos KBA 冒烟命令
- 非目标：真机推理、链 MNN 原生、Maven 发版
- 偏差：Plan 原写「显式 iosMain dependsOn」；Kotlin 2.1 默认层级已提供，显式边会告警，故不手工 dependsOn

### fix · review P2

- [FIX] P2-load-message：`unavailableReason` 分端文案；`MnnProvider` load 使用之
- [FIX] P2-ohos-howto：README/CONTRIBUTING 补 includeBuild 与 `compileKotlinOhosArm64`
