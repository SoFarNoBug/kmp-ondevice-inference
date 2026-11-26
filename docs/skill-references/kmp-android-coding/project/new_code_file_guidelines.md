doc_version: 20261126_1
layer: L3

# 新建代码文件准则（L3）

**级别**：核心规范（强制）。

## 规则

1. **新建文件优先 Kotlin**（KMP `commonMain` 优先）；模块：`:inference-core` / `:inference-mnn`。
2. 新逻辑要新文件时，**默认开 `.kt`**。例外（须 changelog 留痕）：强耦合 Java 注解处理器等。
3. 新建类建议带文件头：
   ```kotlin
   /**
    * @CreateDate: yyyy/MM/dd
    * @Author: 作者名
    * @Description: 功能描述
    */
   ```
4. 不要求顺手把既有文件改语言；只约束**新建**。

## 自检

- 新增 `.java` 是否有例外理由？
- 公开 API 是否落在正确模块（core vs mnn）？
