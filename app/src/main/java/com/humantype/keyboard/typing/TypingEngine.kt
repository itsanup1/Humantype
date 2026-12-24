package com.humantype.keyboard.typing

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Job
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * Inserts text one unit at a time, in order, with a fixed pause between insertions.
 *
 * The engine knows nothing about Android. Each unit is handed to a `sink`, which returns
 * false when the destination can no longer accept text; the engine then stops. The pause
 * uses [delay], so no thread is ever blocked.
 */
class TypingEngine(
    private val scope: CoroutineScope,
    private val intervalMs: Long = DEFAULT_INTERVAL_MS,
) {
    private val _state = MutableStateFlow<TypingState>(TypingState.Idle)
    val state: StateFlow<TypingState> = _state.asStateFlow()

    val isTyping: Boolean get() = _state.value is TypingState.Typing

    private var job: Job? = null
    private var stopReason = StopReason.USER

    /** Starts typing [text]. Returns false if already typing or there is nothing to type. */
    fun start(text: String, sink: (String) -> Boolean): Boolean {
        if (isTyping) return false
        val units = TextUnits.split(TextUnits.normalize(text))
        if (units.isEmpty()) return false

        stopReason = StopReason.USER
        _state.value = TypingState.Typing(typed = 0, total = units.size)
        // ATOMIC: the body always runs, so a stop requested right away still ends in
        // the Stopped state instead of leaving the engine stuck in Typing.
        job = scope.launch(start = CoroutineStart.ATOMIC) { type(units, sink) }
        return true
    }

    fun stop(reason: StopReason = StopReason.USER) {
        if (!isTyping) return
        stopReason = reason
        job?.cancel()
    }

    /** Clears a finished or stopped result back to idle. Does nothing while typing. */
    fun reset() {
        if (!isTyping) _state.value = TypingState.Idle
    }

    private suspend fun type(units: List<String>, sink: (String) -> Boolean) {
        var typed = 0
        try {
            for ((index, unit) in units.withIndex()) {
                if (index > 0) delay(intervalMs)
                currentCoroutineContext().ensureActive()

                val accepted = runCatching { sink(unit) }.getOrDefault(false)
                if (!accepted) {
                    _state.value = TypingState.Stopped(typed, units.size, StopReason.TARGET_LOST)
                    return
                }
                typed = index + 1
                _state.value = TypingState.Typing(typed, units.size)
            }
            _state.value = TypingState.Finished(units.size)
        } catch (e: CancellationException) {
            _state.value = TypingState.Stopped(typed, units.size, stopReason)
            throw e
        }
    }

    companion object {
        /** Fixed pause between insertions for now. Variable timing comes in a later stage. */
        const val DEFAULT_INTERVAL_MS = 100L
    }
}
