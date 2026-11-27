package com.jlj.kmp.inference.mnn

import com.jlj.kmp.inference.InferenceEvent
import com.jlj.kmp.inference.InferenceOptions
import com.jlj.kmp.inference.ModelRef
import com.jlj.kmp.inference.OnDeviceInference
import com.jlj.kmp.inference.TextGeneration
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Assume.assumeTrue
import org.junit.Before
import org.junit.Test
import java.io.File

/**
 * @CreateDate: 2026/11/27
 * @Author: SoFarNoBug
 * @Description: Android 真链文本闭环；无 prebuilt / 无模型则 skip。
 */
class MnnTextLoopTest {
    @Before
    fun setUp() {
        OnDeviceInference.resetForTests()
        OnDeviceInference.install(MnnProvider())
    }

    @After
    fun tearDown() {
        OnDeviceInference.resetForTests()
    }

    @Test
    fun loadRunEmitsFinalTextAndDone() = runBlocking {
        assumeNativeAndModel()
        val session = OnDeviceInference.load(
            ModelRef(
                path = BuildConfig.MNN_MODEL_PATH,
                format = "mnn",
                options = mapOf(InferenceOptions.MAX_TOKENS to 32),
            ),
        )
        try {
            val events = withTimeout(180_000L) {
                session.run(
                    TextGeneration("Hello"),
                    mapOf(InferenceOptions.MAX_TOKENS to 32),
                ).toList()
            }
            assertTrue(
                "expected FinalText, got $events",
                events.any { it is InferenceEvent.FinalText },
            )
            assertTrue(
                "expected Done, got $events",
                events.any { it is InferenceEvent.Done },
            )
        } finally {
            session.close()
        }
    }

    @Test
    fun stopDuringRunEmitsCancelled() = runBlocking {
        assumeNativeAndModel()
        val session = OnDeviceInference.load(
            ModelRef(
                path = BuildConfig.MNN_MODEL_PATH,
                format = "mnn",
                options = mapOf(InferenceOptions.MAX_TOKENS to 256),
            ),
        )
        try {
            val events = withTimeout(180_000L) {
                val flow = session.run(
                    TextGeneration("Write a long story about the ocean."),
                    mapOf(InferenceOptions.MAX_TOKENS to 256),
                )
                val collected = mutableListOf<InferenceEvent>()
                flow.collect { ev ->
                    collected += ev
                    if (ev is InferenceEvent.PartialText) {
                        session.stop()
                    }
                }
                collected
            }
            assertTrue(
                "expected Cancelled after stop, got $events",
                events.any { it is InferenceEvent.Cancelled },
            )
        } finally {
            session.close()
        }
    }

    private fun assumeNativeAndModel() {
        assumeTrue(
            "MNN prebuilt not present; skip instrumented loop",
            BuildConfig.MNN_PREBUILT_READY,
        )
        assumeTrue(
            "MnnNativeBridge unavailable (JNI not packaged)",
            MnnNativeBridge.isAvailable,
        )
        val path = BuildConfig.MNN_MODEL_PATH.trim()
        assumeTrue("mnn.model.path empty in local.properties", path.isNotEmpty())
        val config = File(resolveConfigPath(path))
        assumeTrue("config not found: ${config.absolutePath}", config.isFile)
    }
}
