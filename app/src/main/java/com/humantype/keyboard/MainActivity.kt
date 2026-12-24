package com.humantype.keyboard

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.humantype.keyboard.core.KeyboardSetup
import com.humantype.keyboard.core.KeyboardStatus
import com.humantype.keyboard.navigation.HumanTypeNavHost
import com.humantype.keyboard.ui.theme.HumanTypeTheme

/**
 * Single-activity host for the Compose UI. All screens live in [HumanTypeNavHost].
 *
 * This is the companion app. The keyboard itself is
 * [com.humantype.keyboard.ime.HumanTypeInputMethodService].
 */
class MainActivity : ComponentActivity() {

    private var keyboardStatus by mutableStateOf(KeyboardStatus.NOT_ENABLED)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        keyboardStatus = KeyboardSetup.status(this)
        setContent {
            HumanTypeTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background,
                ) {
                    HumanTypeNavHost(keyboardStatus = keyboardStatus)
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        keyboardStatus = KeyboardSetup.status(this)
    }

    // Also refresh when a system dialog (the keyboard picker) closes over this activity.
    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) keyboardStatus = KeyboardSetup.status(this)
    }
}
