package com.humantype.keyboard.ui.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.humantype.keyboard.R
import com.humantype.keyboard.core.AppInfo
import com.humantype.keyboard.core.KeyboardSetup
import com.humantype.keyboard.core.KeyboardStatus
import com.humantype.keyboard.ui.components.HumanTypeCard
import com.humantype.keyboard.ui.components.HumanTypeTopBar
import com.humantype.keyboard.ui.components.SectionHeader
import com.humantype.keyboard.ui.components.SettingsItem
import com.humantype.keyboard.ui.components.label

@Composable
fun SettingsScreen(
    keyboardStatus: KeyboardStatus,
    onNavigateBack: () -> Unit,
    onOpenAbout: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val appInfo = remember(context) { AppInfo.from(context) }

    Scaffold(
        modifier = modifier,
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            HumanTypeTopBar(
                title = stringResource(R.string.settings_title),
                onNavigateBack = onNavigateBack,
            )
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            SectionHeader(text = stringResource(R.string.settings_section_keyboard))
            HumanTypeCard {
                SettingsItem(
                    title = stringResource(R.string.settings_enable_keyboard_title),
                    summary = keyboardStatus.label(),
                    onClick = { KeyboardSetup.openInputMethodSettings(context) },
                )
                SettingsItem(
                    title = stringResource(R.string.settings_choose_keyboard_title),
                    summary = stringResource(R.string.settings_choose_keyboard_summary),
                    onClick = { KeyboardSetup.showInputMethodPicker(context) },
                )
            }

            SectionHeader(
                text = stringResource(R.string.settings_section_appearance),
                modifier = Modifier.padding(top = 12.dp),
            )
            HumanTypeCard {
                SettingsItem(
                    title = stringResource(R.string.settings_theme_title),
                    summary = stringResource(R.string.settings_theme_summary),
                )
            }

            SectionHeader(
                text = stringResource(R.string.settings_section_privacy),
                modifier = Modifier.padding(top = 12.dp),
            )
            HumanTypeCard {
                SettingsItem(
                    title = stringResource(R.string.settings_offline_title),
                    summary = stringResource(R.string.settings_offline_summary),
                )
            }

            SectionHeader(
                text = stringResource(R.string.settings_section_about),
                modifier = Modifier.padding(top = 12.dp),
            )
            HumanTypeCard {
                SettingsItem(
                    title = stringResource(R.string.settings_about_title),
                    summary = stringResource(R.string.settings_about_summary, appInfo.versionName),
                    onClick = onOpenAbout,
                    leadingIcon = Icons.Filled.Info,
                    trailingContent = {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = null,
                        )
                    },
                )
            }
        }
    }
}
