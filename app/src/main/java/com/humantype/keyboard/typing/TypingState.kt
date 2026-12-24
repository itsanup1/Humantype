package com.humantype.keyboard.typing

enum class StopReason {
    /** The user pressed Stop. */
    USER,

    /** The target field was closed or replaced (different field or app, keyboard switched). */
    FIELD_CHANGED,

    /** The target connection refused text, so it is no longer valid. */
    TARGET_LOST,
}

sealed interface TypingState {
    data object Idle : TypingState

    /** [typed] of [total] units have been inserted so far. */
    data class Typing(val typed: Int, val total: Int) : TypingState

    data class Finished(val total: Int) : TypingState

    data class Stopped(val typed: Int, val total: Int, val reason: StopReason) : TypingState
}
