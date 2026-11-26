package com.jlj.kmp.inference

/**
 * @CreateDate: 2026/11/26
 * @Author: SoFarNoBug
 * @Description: 文本任务 KV 复用模式（ADR 0009）。默认 Full；Append/Reset 需 kvCacheReuse。
 */
enum class KvMode {
    /** 整段 prompt 重算（默认）。 */
    Full,
    /** 业务只传新增后缀；依赖上一轮成功 Done 留下的有效小抄。 */
    Append,
    /** 只清小抄、不生成；成功以 Done 收场。 */
    Reset,
}
