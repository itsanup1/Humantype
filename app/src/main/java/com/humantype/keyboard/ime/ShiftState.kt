package com.humantype.keyboard.ime

import java.util.Locale

/** Shift behaviour: off, one capital letter, or caps lock (double-tap shift). */
enum class ShiftState {
    OFF,
    ONCE,
    LOCKED,
    ;

    /** State after the user taps the shift key. */
    fun afterShiftTap(isDoubleTap: Boolean): ShiftState = when (this) {
        OFF -> ONCE
        ONCE -> if (isDoubleTap) LOCKED else OFF
        LOCKED -> OFF
    }

    fun apply(text: String): String =
        if (this == OFF) text else text.uppercase(Locale.ROOT)
}
