package com.jlj.kmp.inference

/**
 * @CreateDate: 2026/11/26
 * @Author: SoFarNoBug
 * @Description: 进程内总入口门面：install / load / capability（ADR 0007）。
 */
object OnDeviceInference {
    private var provider: Provider? = null

    fun install(provider: Provider) {
        this.provider = provider
    }

    /** 清除已安装 Provider（测试辅助；预研无公开 uninstall）。 */
    fun resetForTests() {
        provider = null
    }

    val capability: Capability
        get() = requireProvider().capability

    suspend fun load(model: ModelRef): Session {
        val p = requireProvider()
        InferenceOptions.validateKnownOptions(model.options)
        return p.createSession(model)
    }

    private fun requireProvider(): Provider {
        return provider
            ?: throw InferenceException(
                InferenceErrorCode.NotInstalled,
                "Call OnDeviceInference.install(Provider) first",
            )
    }
}
