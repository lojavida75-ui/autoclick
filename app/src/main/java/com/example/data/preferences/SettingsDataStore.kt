package com.example.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.OverlayPreferences
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "pulse_overlay_prefs")

class SettingsDataStore(private val context: Context) {

    private object Keys {
        val ORB_SIZE_DP = intPreferencesKey("orb_size_dp")
        val TARGET_OPACITY = floatPreferencesKey("target_opacity")
        val SNAP_TO_EDGE = booleanPreferencesKey("snap_to_edge")
        val LOCK_ORB_POSITION = booleanPreferencesKey("lock_orb_position")
        val SHOW_NEON_TRAILS = booleanPreferencesKey("show_neon_trails")
        val VIBRATION_FEEDBACK = booleanPreferencesKey("vibration_feedback")
        val DEFAULT_TAP_INTERVAL_MS = longPreferencesKey("default_tap_interval_ms")
        val DEFAULT_SWIPE_DURATION_MS = longPreferencesKey("default_swipe_duration_ms")
    }

    val preferencesFlow: Flow<OverlayPreferences> = context.dataStore.data.map { prefs ->
        OverlayPreferences(
            orbSizeDp = prefs[Keys.ORB_SIZE_DP] ?: 64,
            targetOpacity = prefs[Keys.TARGET_OPACITY] ?: 0.88f,
            snapOrbToEdge = prefs[Keys.SNAP_TO_EDGE] ?: true,
            lockOrbPosition = prefs[Keys.LOCK_ORB_POSITION] ?: false,
            showNeonTrails = prefs[Keys.SHOW_NEON_TRAILS] ?: true,
            vibrationFeedback = prefs[Keys.VIBRATION_FEEDBACK] ?: true,
            defaultTapIntervalMs = prefs[Keys.DEFAULT_TAP_INTERVAL_MS] ?: 300L,
            defaultSwipeDurationMs = prefs[Keys.DEFAULT_SWIPE_DURATION_MS] ?: 380L
        )
    }

    suspend fun updateOrbSize(sizeDp: Int) {
        context.dataStore.edit { it[Keys.ORB_SIZE_DP] = sizeDp.coerceIn(48, 72) }
    }

    suspend fun updateTargetOpacity(opacity: Float) {
        context.dataStore.edit { it[Keys.TARGET_OPACITY] = opacity.coerceIn(0.35f, 1.0f) }
    }

    suspend fun updateSnapToEdge(enabled: Boolean) {
        context.dataStore.edit { it[Keys.SNAP_TO_EDGE] = enabled }
    }

    suspend fun updateLockOrbPosition(enabled: Boolean) {
        context.dataStore.edit { it[Keys.LOCK_ORB_POSITION] = enabled }
    }

    suspend fun updateShowNeonTrails(enabled: Boolean) {
        context.dataStore.edit { it[Keys.SHOW_NEON_TRAILS] = enabled }
    }

    suspend fun updateVibrationFeedback(enabled: Boolean) {
        context.dataStore.edit { it[Keys.VIBRATION_FEEDBACK] = enabled }
    }

    suspend fun updateDefaultTapInterval(intervalMs: Long) {
        context.dataStore.edit { it[Keys.DEFAULT_TAP_INTERVAL_MS] = intervalMs.coerceIn(25L, 60000L) }
    }

    suspend fun updateDefaultSwipeDuration(durationMs: Long) {
        context.dataStore.edit { it[Keys.DEFAULT_SWIPE_DURATION_MS] = durationMs.coerceIn(60L, 5000L) }
    }
}
