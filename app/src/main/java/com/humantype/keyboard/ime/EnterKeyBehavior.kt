package com.humantype.keyboard.ime

import android.view.inputmethod.EditorInfo

object EnterKeyBehavior {

    /**
     * The editor action (Search, Send, Go, ...) the Enter key should trigger for the
     * given `imeOptions`, or null when Enter should insert a newline instead.
     */
    fun editorAction(imeOptions: Int): Int? {
        if (imeOptions and EditorInfo.IME_FLAG_NO_ENTER_ACTION != 0) return null
        val action = imeOptions and EditorInfo.IME_MASK_ACTION
        return if (action == EditorInfo.IME_ACTION_NONE || action == EditorInfo.IME_ACTION_UNSPECIFIED) {
            null
        } else {
            action
        }
    }
}
