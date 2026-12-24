package com.humantype.keyboard.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.humantype.keyboard.R
import com.humantype.keyboard.core.KeyboardStatus

/** Short user-facing name of a [KeyboardStatus]. */
@Composable
fun KeyboardStatus.label(): String = stringResource(
    when (this) {
        KeyboardStatus.NOT_ENABLED -> R.string.home_status_value
        KeyboardStatus.ENABLED_NOT_SELECTED -> R.string.home_status_enabled_not_selected
        KeyboardStatus.ACTIVE -> R.string.home_status_active
    },
)
