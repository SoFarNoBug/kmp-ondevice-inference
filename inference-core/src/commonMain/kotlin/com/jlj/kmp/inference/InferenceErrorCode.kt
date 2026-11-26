package com.jlj.kmp.inference

/**
 * @CreateDate: 2026/11/26
 * @Author: SoFarNoBug
 * @Description: 封闭错误码：用于 load/run 同步抛错与 Error 事件（ADR 0007/0008/0009）。
 */
enum class InferenceErrorCode {
    NotInstalled,
    ModelNotFound,
    FormatMismatch,
    LoadFailed,
    UnsupportedTask,
    AlreadyRunning,
    Cancelled,
    SessionClosed,
    KvInvalid,
    InferenceFailed,
}
