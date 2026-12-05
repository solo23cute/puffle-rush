package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.audio.SoundEngine
import com.example.data.repository.PuffleRepository
import com.example.ui.MainAppScreen
import com.example.ui.auth.AuthScreen
import com.example.ui.screens.RolloOfflineScreen
import com.example.ui.auth.authStateFlow
import com.example.ui.theme.PuffleRushTheme
import com.example.data.local.RolloProgress
import com.example.ui.viewmodel.PuffleViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        SoundEngine.initialize(applicationContext)
        enableEdgeToEdge()
        setContent {
            PuffleRushTheme {
                AppNavigation()
            }
        }
    }
}

private enum class AppStage { AUTH, OFFLINE, ONLINE }

@Composable
fun AppNavigation(auth: FirebaseAuth = Firebase.auth) {
    val currentUser by auth.authStateFlow().collectAsStateWithLifecycle(initialValue = auth.currentUser)
    val user = currentUser
    var offlinePlay by remember { mutableStateOf(false) }
    val stage = when {
        offlinePlay -> AppStage.OFFLINE
        user != null -> AppStage.ONLINE
        else -> AppStage.AUTH
    }

    AnimatedContent(
        targetState = stage,
        transitionSpec = {
            (fadeIn(animationSpec = tween(420)) +
                scaleIn(initialScale = 0.96f, animationSpec = tween(420))) togetherWith
                fadeOut(animationSpec = tween(220))
        },
        label = "app_stage"
    ) { target ->
        when (target) {
            AppStage.OFFLINE -> RolloOfflineScreen()

            AppStage.AUTH -> AuthScreen(
                onAuthSuccess = {},
                onPlayOffline = { offlinePlay = true }
            )

            AppStage.ONLINE -> {
                val activeUser = user
                if (activeUser == null) {
                    AuthScreen(
                        onAuthSuccess = {},
                        onPlayOffline = { offlinePlay = true }
                    )
                } else {
                    val uid = activeUser.uid
                    val displayName = activeUser.displayName ?: "Puffle Keeper"
                    key(uid) {
                        val viewModel: PuffleViewModel = viewModel(
                            key = uid,
                            factory = viewModelFactory {
                                initializer {
                                    val app = checkNotNull(this[APPLICATION_KEY]) {
                                        "APPLICATION_KEY missing from CreationExtras"
                                    }
                                    val databaseId = app.getString(R.string.firestore_database_id)
                                    val db = FirebaseFirestore.getInstance(databaseId)
                                    PuffleViewModel(
                                        repository = PuffleRepository(db, auth),
                                        currentUserId = uid,
                                        initialDisplayName = displayName,
                                        rolloProgress = RolloProgress(
                                            app.getSharedPreferences(RolloProgress.PREFS_NAME, android.content.Context.MODE_PRIVATE)
                                        ),
                                        offlineSavePrefs = app.getSharedPreferences(
                                            com.example.data.local.OfflineSaveStore.PREFS_NAME,
                                            android.content.Context.MODE_PRIVATE
                                        )
                                    )
                                }
                            }
                        )
                        MainAppScreen(viewModel = viewModel)
                    }
                }
            }
        }
    }
}
