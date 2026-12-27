package com.example.ui.auth

import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

/**
 * Clears both the Firebase session and the cached credential-provider state.
 * The UI supplies its composition scope so the suspend credential call is lifecycle-bound.
 */
fun signOutUser(
    credentialManager: CredentialManager,
    scope: CoroutineScope
) {
    scope.launch {
        FirebaseAuth.getInstance().signOut()
        runCatching {
            credentialManager.clearCredentialState(ClearCredentialStateRequest())
        }
    }
}
