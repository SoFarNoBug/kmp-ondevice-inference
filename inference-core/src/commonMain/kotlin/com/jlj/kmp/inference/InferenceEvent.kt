package com.jlj.kmp.inference

/**
 * @CreateDate: 2026/11/26
 * @Author: SoFarNoBug
 * @Description: run 过程中/结束后经 Flow 回传的结果事件（ADR 0007）。
 */
sealed class InferenceEvent {
    data class PartialText(val delta: String) : InferenceEvent()
    data class FinalText(val text: String) : InferenceEvent()
    data class Image(val path: String, val mime: String? = null) : InferenceEvent()
    data class Audio(val path: String, val mime: String? = null) : InferenceEvent()
    data class Progress(val fraction: Float? = null, val message: String? = null) : InferenceEvent()
    data class Raw(val type: String, val payload: ByteArray, val mime: String? = null) : InferenceEvent() {
        override fun equals(other: Any?): Boolean {
            if (this === other) return true
            if (other == null || this::class != other::class) return false
            other as Raw
            return type == other.type && payload.contentEquals(other.payload) && mime == other.mime
        }

        override fun hashCode(): Int {
            var result = type.hashCode()
            result = 31 * result + payload.contentHashCode()
            result = 31 * result + (mime?.hashCode() ?: 0)
            return result
        }
    }

    data object Done : InferenceEvent()
    data object Cancelled : InferenceEvent()
    data class Error(val code: InferenceErrorCode, val message: String? = null) : InferenceEvent()
}
