package com.humantype.keyboard.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable

/**
 * Material 3 theme. Follows the device's light/dark setting.
 * Dynamic color is deliberately not used so the HumanType palette stays consistent.
 */
@Composable
fun HumanTypeTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = HumanTypeTypography,
        content = content,
    )
}
