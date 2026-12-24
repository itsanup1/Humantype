package com.humantype.keyboard.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.disabled
import androidx.compose.ui.semantics.semantics

/**
 * A single row used on the Settings screen and the Home screen's settings entry.
 *
 * Rows with no [onClick] are informational. Rows with `enabled = false` are shown
 * dimmed and are announced as disabled to accessibility services.
 */
@Composable
fun SettingsItem(
    title: String,
    summary: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    onClick: (() -> Unit)? = null,
    leadingIcon: ImageVector? = null,
    trailingContent: (@Composable () -> Unit)? = null,
) {
    val leading: (@Composable () -> Unit)? = if (leadingIcon != null) {
        { Icon(imageVector = leadingIcon, contentDescription = null) }
    } else {
        null
    }

    val clickModifier = if (onClick != null && enabled) {
        Modifier.clickable(onClick = onClick)
    } else {
        Modifier
    }

    ListItem(
        headlineContent = { Text(text = title) },
        supportingContent = { Text(text = summary) },
        leadingContent = leading,
        trailingContent = trailingContent,
        colors = ListItemDefaults.colors(containerColor = Color.Transparent),
        modifier = modifier
            .then(clickModifier)
            .alpha(if (enabled) 1f else 0.5f)
            .semantics { if (!enabled) disabled() },
    )
}
