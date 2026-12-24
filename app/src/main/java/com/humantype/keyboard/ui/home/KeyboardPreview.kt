package com.humantype.keyboard.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.unit.dp
import com.humantype.keyboard.R
import com.humantype.keyboard.ui.components.HumanTypeCard

private val LetterRows = listOf("QWERTYUIOP", "ASDFGHJKL", "ZXCVBNM")

/**
 * A static, non-interactive picture of a keyboard layout.
 *
 * It has no click handlers and never produces text. It only previews where the
 * real keyboard's look will eventually be.
 */
@Composable
fun KeyboardPreview(modifier: Modifier = Modifier) {
    val previewDescription = stringResource(R.string.home_preview_description)

    HumanTypeCard(modifier = modifier) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = stringResource(R.string.home_preview_title),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                    .padding(8.dp)
                    // Screen readers should hear one description, not every letter.
                    .clearAndSetSemantics { contentDescription = previewDescription },
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                LetterRows.forEach { letters ->
                    KeyRow(letters = letters)
                }
                SpaceRow()
            }

            Text(
                text = stringResource(R.string.home_preview_caption),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun KeyRow(letters: String) {
    // Every row spans 10 key-widths so the rows line up like a real keyboard.
    val sideSpace = (10 - letters.length) / 2f

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        if (sideSpace > 0f) Spacer(modifier = Modifier.weight(sideSpace))
        letters.forEach { letter ->
            Key(label = letter.toString())
        }
        if (sideSpace > 0f) Spacer(modifier = Modifier.weight(sideSpace))
    }
}

@Composable
private fun SpaceRow() {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Spacer(modifier = Modifier.weight(2f))
        Key(label = "", weight = 6f)
        Spacer(modifier = Modifier.weight(2f))
    }
}

@Composable
private fun RowScope.Key(label: String, weight: Float = 1f) {
    Box(
        modifier = Modifier
            .weight(weight)
            .height(40.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(MaterialTheme.colorScheme.surfaceContainerLowest),
        contentAlignment = Alignment.Center,
    ) {
        if (label.isNotEmpty()) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )
        }
    }
}
