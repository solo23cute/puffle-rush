package com.example.data.local

import android.content.SharedPreferences
import com.example.domain.TrailStyle

/**
 * Stores the keeper's chosen rolling trail so it survives tab switches and app restarts.
 */
object TrailPreferences {
    const val PREFS_NAME = "rollo_rush_prefs"
    const val KEY_TRAIL = "selected_trail"

    fun load(preferences: SharedPreferences): TrailStyle =
        TrailStyle.fromName(preferences.getString(KEY_TRAIL, null))

    fun save(preferences: SharedPreferences, trail: TrailStyle) {
        if (preferences.getString(KEY_TRAIL, null) == trail.name) return
        preferences.edit().putString(KEY_TRAIL, trail.name).apply()
    }
}
