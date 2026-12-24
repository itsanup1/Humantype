package com.humantype.keyboard.ime

import androidx.annotation.StringRes
import com.humantype.keyboard.typing.TypingState

/** Everything the keyboard's editor panel needs to draw itself. */
data class PanelUiState(
    val text: String = "",
    val isEditing: Boolean = false,
    val typing: TypingState = TypingState.Idle,
    @StringRes val notice: Int? = null,
)
