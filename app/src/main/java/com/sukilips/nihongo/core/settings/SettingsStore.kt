package com.sukilips.nihongo.core.settings

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore("settings")

enum class ThemeMode { SYSTEM, LIGHT, DARK }

data class Settings(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val tripDate: String = "2027-02-01",   // yyyy-MM-dd，赴日日期
    val dailyGoal: Int = 20,               // 每日複習目標(項)
    val ttsRate: Float = 0.85f,
)

class SettingsStore(private val context: Context) {
    private object K {
        val THEME = stringPreferencesKey("theme")
        val TRIP = stringPreferencesKey("trip_date")
        val GOAL = intPreferencesKey("daily_goal")
        val RATE = floatPreferencesKey("tts_rate")
    }

    val settings: Flow<Settings> = context.dataStore.data.map { p ->
        Settings(
            themeMode = p[K.THEME]?.let { runCatching { ThemeMode.valueOf(it) }.getOrNull() } ?: ThemeMode.SYSTEM,
            tripDate = p[K.TRIP] ?: "2027-02-01",
            dailyGoal = p[K.GOAL] ?: 20,
            ttsRate = p[K.RATE] ?: 0.85f,
        )
    }

    suspend fun setTheme(m: ThemeMode) = context.dataStore.edit { it[K.THEME] = m.name }
    suspend fun setTripDate(d: String) = context.dataStore.edit { it[K.TRIP] = d }
    suspend fun setDailyGoal(g: Int) = context.dataStore.edit { it[K.GOAL] = g }
    suspend fun setTtsRate(r: Float) = context.dataStore.edit { it[K.RATE] = r }
}
