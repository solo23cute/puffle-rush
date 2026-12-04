package com.example.ui.components

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import com.example.data.local.TrailPreferences
import com.example.domain.TrailStyle

/**
 * Remembers the selected trail across tab switches and app restarts by restoring it from
 * SharedPreferences on first composition and saving every change.
 */
@Composable
fun rememberSelectedTrail(): MutableState<TrailStyle> {
    val context = LocalContext.current
    val preferences = remember(context) {
        context.applicationContext.getSharedPreferences(TrailPreferences.PREFS_NAME, Context.MODE_PRIVATE)
    }
    val selectedTrail = remember(preferences) {
        mutableStateOf(TrailPreferences.load(preferences))
    }
    LaunchedEffect(selectedTrail.value) {
        TrailPreferences.save(preferences, selectedTrail.value)
    }
    return selectedTrail
}
