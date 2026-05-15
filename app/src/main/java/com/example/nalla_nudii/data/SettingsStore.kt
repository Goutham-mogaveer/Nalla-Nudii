package com.example.nalla_nudii.data

import android.content.Context
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

data class UserSettings(
    val ttsSpeed: Float = 1.0f,
    val fontScale: Float = 1.0f
)

class SettingsStore(context: Context) {
    private val prefs = context.getSharedPreferences("nalla_nudi_settings", Context.MODE_PRIVATE)
    private val state = MutableStateFlow(
        UserSettings(
            ttsSpeed = prefs.getFloat("tts_speed", 1.0f),
            fontScale = prefs.getFloat("font_scale", 1.0f)
        )
    )

    fun settingsFlow(): Flow<UserSettings> = state.asStateFlow()

    fun updateTtsSpeed(value: Float) {
        prefs.edit().putFloat("tts_speed", value).apply()
        state.value = state.value.copy(ttsSpeed = value)
    }

    fun updateFontScale(value: Float) {
        prefs.edit().putFloat("font_scale", value).apply()
        state.value = state.value.copy(fontScale = value)
    }
}
