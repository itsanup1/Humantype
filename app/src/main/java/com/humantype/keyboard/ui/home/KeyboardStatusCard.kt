package com.humantype.keyboard.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.humantype.keyboard.R
import com.humantype.keyboard.core.KeyboardStatus
import com.humantype.keyboard.ui.components.HumanTypeCard
import com.humantype.keyboard.ui.components.label

/**
 * Shows whether the HumanType keyboard is enabled and selected in Android, read from
 * the system, with a button for the next step.
 */
@Composable
fun KeyboardStatusCard(
    status: KeyboardStatus,
    onEnable: () -> Unit,
    onSelect: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val dotColor = when (status) {
        KeyboardStatus.NOT_ENABLED -> MaterialTheme.colorScheme.outline
        KeyboardStatus.ENABLED_NOT_SELECTED -> MaterialTheme.colorScheme.primary
        KeyboardStatus.ACTIVE -> MaterialTheme.colorScheme.tertiary
    }
    val detail = stringResource(
        when (status) {
            KeyboardStatus.NOT_ENABLED -> R.string.home_status_detail_not_enabled
            KeyboardStatus.ENABLED_NOT_SELECTED -> R.string.home_status_detail_enabled
            KeyboardStatus.ACTIVE -> R.string.home_status_detail_active
        },
    )

    HumanTypeCard(modifier = modifier) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Row(
                modifier = Modifier.semantics(mergeDescendants = true) {},
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(12.dp)
                        .clip(CircleShape)
                        .background(dotColor),
                )
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = stringResource(R.string.home_status_title),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        text = status.label(),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = detail,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            when (status) {
                KeyboardStatus.NOT_ENABLED -> FilledTonalButton(
                    onClick = onEnable,
                    modifier = Modifier.fillMaxWidth(),
                ) { Text(text = stringResource(R.string.home_action_enable)) }

                KeyboardStatus.ENABLED_NOT_SELECTED -> Button(
                    onClick = onSelect,
                    modifier = Modifier.fillMaxWidth(),
                ) { Text(text = stringResource(R.string.home_action_select)) }

                KeyboardStatus.ACTIVE -> OutlinedButton(
                    onClick = onSelect,
                    modifier = Modifier.fillMaxWidth(),
                ) { Text(text = stringResource(R.string.home_action_switch)) }
            }
        }
    }
}
