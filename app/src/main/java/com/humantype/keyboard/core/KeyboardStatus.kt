package com.humantype.keyboard.core

/** Where HumanType stands in Android's keyboard settings. */
enum class KeyboardStatus {
    NOT_ENABLED,
    ENABLED_NOT_SELECTED,
    ACTIVE,
    ;

    companion object {
        fun from(isEnabled: Boolean, isSelected: Boolean): KeyboardStatus = when {
            !isEnabled -> NOT_ENABLED
            isSelected -> ACTIVE
            else -> ENABLED_NOT_SELECTED
        }
    }
}
