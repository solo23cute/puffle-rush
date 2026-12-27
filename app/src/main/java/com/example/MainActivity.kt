package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.ui.screens.RolloOfflineScreen
import com.example.ui.theme.PuffleRushTheme

/**
 * Puffle Rush is a single-player game. Launch the local game directly:
 * no sign-in, account, cloud service, or network connection is required.
 */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PuffleRushTheme {
                RolloOfflineScreen()
            }
        }
    }
}
