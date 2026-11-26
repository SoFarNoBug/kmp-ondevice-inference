package com.jlj.kmp.inference

import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.yield
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertIs
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class SessionLifecycleTest {
    private val testDispatcher = UnconfinedTestDispatcher()

    @AfterTest
    fun tearDown() {
        OnDeviceInference.resetForTests()
    }

    @Test
    fun load_withoutInstall_throwsNotInstalled() = runTest {
        val ex = assertFailsWith<InferenceException> {
            OnDeviceInference.load(ModelRef(path = "/tmp/model"))
        }
        assertEquals(InferenceErrorCode.NotInstalled, ex.code)
    }

    @Test
    fun coldFlow_collectEmitsPartialFinalDone() = runTest {
        OnDeviceInference.install(FakeProvider(dispatcher = testDispatcher))
        val session = OnDeviceInference.load(ModelRef(path = "/fake/model"))
        val events = session.run(TextGeneration("hi")).toList()
        assertEquals(
            listOf(
                InferenceEvent.PartialText("hel"),
                InferenceEvent.PartialText("lo"),
                InferenceEvent.FinalText("hello"),
                InferenceEvent.Done,
            ),
            events,
        )
        session.close()
    }

    @Test
    fun secondRunWhileCollecting_throwsAlreadyRunning() = runTest(testDispatcher) {
        val gate = CompletableDeferred<Unit>()
        OnDeviceInference.install(
            FakeProvider(
                dispatcher = testDispatcher,
                engine = EngineRun { _, _, emit, isStop ->
                    emit(InferenceEvent.PartialText("a"))
                    gate.await()
                    // honour stop if requested while gated
                    if (isStop()) return@EngineRun
                },
            ),
        )
        val session = OnDeviceInference.load(ModelRef(path = "/fake/model"))
        val collector = launch { session.run(TextGeneration("x")).toList() }
        yield()
        val ex = assertFailsWith<InferenceException> {
            session.run(TextGeneration("y"))
        }
        assertEquals(InferenceErrorCode.AlreadyRunning, ex.code)
        session.stop()
        gate.complete(Unit)
        collector.join()
        session.close()
    }

    @Test
    fun cancelCollect_releasesRunningSlot() = runTest(testDispatcher) {
        // Cancelling the collector stops the engine (≡ stop). Trailing Cancelled may not be
        // observable by a cancelled collector; that path is covered by stop_emitsCancelled.
        val gate = CompletableDeferred<Unit>()
        OnDeviceInference.install(
            FakeProvider(
                dispatcher = testDispatcher,
                engine = EngineRun { _, _, emit, _ ->
                    emit(InferenceEvent.PartialText("a"))
                    gate.await()
                },
            ),
        )
        val session = OnDeviceInference.load(ModelRef(path = "/fake/model"))
        val job = launch {
            session.run(TextGeneration("x")).collect { }
        }
        yield()
        assertFailsWith<InferenceException> {
            session.run(TextGeneration("y"))
        }.also { assertEquals(InferenceErrorCode.AlreadyRunning, it.code) }
        job.cancel()
        job.join()
        gate.complete(Unit)
        yield()
        val events = session.run(TextGeneration("z")).toList()
        assertTrue(events.isNotEmpty())
        session.close()
    }

    @Test
    fun close_thenRun_throwsSessionClosed() = runTest {
        OnDeviceInference.install(FakeProvider(dispatcher = testDispatcher))
        val session = OnDeviceInference.load(ModelRef(path = "/fake/model"))
        session.close()
        val ex = assertFailsWith<InferenceException> {
            session.run(TextGeneration("x"))
        }
        assertEquals(InferenceErrorCode.SessionClosed, ex.code)
    }

    @Test
    fun illegalOptionKey_throwsOnLoad() = runTest {
        OnDeviceInference.install(FakeProvider(dispatcher = testDispatcher))
        val ex = assertFailsWith<InferenceException> {
            OnDeviceInference.load(
                ModelRef(
                    path = "/fake/model",
                    options = mapOf("numthreads" to 2),
                ),
            )
        }
        assertEquals(InferenceErrorCode.InferenceFailed, ex.code)
    }

    @Test
    fun stop_emitsCancelled() = runTest(testDispatcher) {
        val gate = CompletableDeferred<Unit>()
        OnDeviceInference.install(
            FakeProvider(
                dispatcher = testDispatcher,
                engine = EngineRun { _, _, emit, isStop ->
                    emit(InferenceEvent.PartialText("a"))
                    gate.await()
                    if (isStop()) return@EngineRun
                },
            ),
        )
        val session = OnDeviceInference.load(ModelRef(path = "/fake/model"))
        val deferred = async {
            session.run(TextGeneration("x")).toList()
        }
        yield()
        session.stop()
        gate.complete(Unit)
        val events = deferred.await()
        assertTrue(events.any { it is InferenceEvent.PartialText }, "events=$events")
        assertIs<InferenceEvent.Cancelled>(events.last())
        session.close()
    }

    private class FakeProvider(
        private val dispatcher: kotlinx.coroutines.CoroutineDispatcher,
        private val engine: EngineRun = EngineRun { _, _, emit, _ ->
            emit(InferenceEvent.PartialText("hel"))
            emit(InferenceEvent.PartialText("lo"))
            emit(InferenceEvent.FinalText("hello"))
            emit(InferenceEvent.Done)
        },
    ) : Provider {
        override val capability: Capability = Capability(
            supportedTasks = setOf(TextGeneration::class),
            streamingText = true,
            backends = setOf(ComputeBackend.CPU),
            kvCacheReuse = false,
        )

        override suspend fun createSession(model: ModelRef): Session {
            InferenceOptions.validateKnownOptions(model.options)
            return ControlledSession(
                capability = capability,
                modelOptions = model.options,
                engineRun = engine,
                inferenceDispatcher = dispatcher,
            )
        }
    }
}
