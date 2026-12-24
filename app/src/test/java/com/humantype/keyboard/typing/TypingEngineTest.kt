package com.humantype.keyboard.typing

import java.util.concurrent.CopyOnWriteArrayList
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class TypingEngineTest {

    private lateinit var scope: CoroutineScope
    private lateinit var engine: TypingEngine

    @Before
    fun setUp() {
        scope = CoroutineScope(Job() + Dispatchers.Default)
        engine = TypingEngine(scope, intervalMs = 1)
    }

    @After
    fun tearDown() {
        scope.cancel()
    }

    private fun awaitFinished(): TypingState = runBlocking {
        withTimeout(5_000) { engine.state.first { it !is TypingState.Typing } }
    }

    @Test
    fun defaultIntervalIs100Ms() {
        assertEquals(100L, TypingEngine.DEFAULT_INTERVAL_MS)
    }

    @Test
    fun insertsEveryUnitInOriginalOrder() {
        val text = "Hello, world.\nOk \uD83D\uDE00!"
        val received = CopyOnWriteArrayList<String>()

        assertTrue(engine.start(text) { received.add(it) })
        val result = awaitFinished()

        assertEquals(TextUnits.split(text), received.toList())
        assertEquals(text, received.joinToString(""))
        assertEquals(TypingState.Finished(received.size), result)
    }

    @Test
    fun windowsLineEndingsBecomeSingleNewlines() {
        val received = CopyOnWriteArrayList<String>()
        engine.start("a\r\nb") { received.add(it) }
        awaitFinished()
        assertEquals("a\nb", received.joinToString(""))
    }

    @Test
    fun emptyTextIsNotStarted() {
        assertFalse(engine.start("") { true })
        assertEquals(TypingState.Idle, engine.state.value)
    }

    @Test
    fun stopsWhenTheTargetRefusesText() {
        val received = CopyOnWriteArrayList<String>()
        engine.start("abcdef") {
            if (received.size == 2) false else received.add(it)
        }
        val result = awaitFinished()

        assertEquals(listOf("a", "b"), received.toList())
        assertEquals(TypingState.Stopped(2, 6, StopReason.TARGET_LOST), result)
    }

    @Test
    fun stopsWhenTheSinkThrows() {
        engine.start("abc") { error("connection died") }
        val result = awaitFinished()
        assertEquals(TypingState.Stopped(0, 3, StopReason.TARGET_LOST), result)
    }

    @Test
    fun userStopEndsTypingAndKeepsWhatWasInserted() {
        val received = CopyOnWriteArrayList<String>()
        engine.start("abcdef") {
            received.add(it)
            if (received.size == 2) engine.stop()
            true
        }
        val result = awaitFinished()

        assertEquals(listOf("a", "b"), received.toList())
        assertEquals(TypingState.Stopped(2, 6, StopReason.USER), result)
    }

    @Test
    fun stopReasonIsReported() {
        val received = CopyOnWriteArrayList<String>()
        engine.start("abcdef") {
            received.add(it)
            if (received.size == 1) engine.stop(StopReason.FIELD_CHANGED)
            true
        }
        assertEquals(TypingState.Stopped(1, 6, StopReason.FIELD_CHANGED), awaitFinished())
    }

    @Test
    fun cannotStartTwiceAtOnce() {
        val gate = java.util.concurrent.CountDownLatch(1)
        engine.start("abc") { gate.await(); true }
        assertFalse(engine.start("xyz") { true })
        gate.countDown()
        awaitFinished()
    }

    @Test
    fun canTypeAgainAfterFinishing() {
        engine.start("a") { true }
        awaitFinished()
        engine.reset()
        assertEquals(TypingState.Idle, engine.state.value)

        val received = CopyOnWriteArrayList<String>()
        assertTrue(engine.start("b") { received.add(it) })
        awaitFinished()
        assertEquals(listOf("b"), received.toList())
    }
}
