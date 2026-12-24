package com.humantype.keyboard

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.humantype.keyboard.navigation.HumanTypeNavHost
import com.humantype.keyboard.ui.theme.HumanTypeTheme

/**
 * Single-activity host for the Compose UI. All screens live in [HumanTypeNavHost].
 *
 * Note: this is the companion *app*. The keyboard itself (an InputMethodService)
 * does not exist yet and will be added in a later stage.
 */
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            HumanTypeTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background,
                ) {
                    HumanTypeNavHost()
                }
            }
        }
    }
}
