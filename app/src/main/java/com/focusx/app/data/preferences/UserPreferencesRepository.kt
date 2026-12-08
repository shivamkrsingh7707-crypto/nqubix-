package com.focusx.app.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.focusx.app.data.model.ThemeMode
import com.focusx.app.data.model.TimerMode
import com.focusx.app.data.model.TimerState
import com.focusx.app.data.model.TimerStatus
import com.focusx.app.data.model.UserPreferences
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "focusx_prefs")

class UserPreferencesRepository(private val context: Context) {

    private object Keys {
        val USER_NAME = stringPreferencesKey("user_name")
        val FOCUS_MINUTES = intPreferencesKey("focus_minutes")
        val SHORT_BREAK_MINUTES = intPreferencesKey("short_break_minutes")
        val LONG_BREAK_MINUTES = intPreferencesKey("long_break_minutes")
        val SESSIONS_BEFORE_LONG_BREAK = intPreferencesKey("sessions_before_long_break")
        val DAILY_GOAL_MINUTES = intPreferencesKey("daily_goal_minutes")
        val AUTO_START_BREAKS = booleanPreferencesKey("auto_start_breaks")
        val AUTO_START_FOCUS = booleanPreferencesKey("auto_start_focus")
        val SOUND_ENABLED = booleanPreferencesKey("sound_enabled")
        val VIBRATION_ENABLED = booleanPreferencesKey("vibration_enabled")
        val THEME_MODE = stringPreferencesKey("theme_mode")

        // Timer state restoration keys
        val TIMER_MODE = stringPreferencesKey("timer_mode")
        val TIMER_STATUS = stringPreferencesKey("timer_status")
        val TIMER_REMAINING_SECONDS = intPreferencesKey("timer_remaining_seconds")
        val TIMER_TOTAL_SECONDS = intPreferencesKey("timer_total_seconds")
        val TIMER_SELECTED_SUBJECT_ID = longPreferencesKey("timer_selected_subject_id")
        val TIMER_COMPLETED_CYCLES = intPreferencesKey("timer_completed_cycles")
        val TIMER_SESSION_START_MS = longPreferencesKey("timer_session_start_ms")
        val TIMER_TARGET_END_MS = longPreferencesKey("timer_target_end_ms")
    }

    val userPreferencesFlow: Flow<UserPreferences> = context.dataStore.data.map { prefs ->
        UserPreferences(
            userName = prefs[Keys.USER_NAME] ?: "Scholar",
            focusDurationMinutes = prefs[Keys.FOCUS_MINUTES] ?: 25,
            shortBreakMinutes = prefs[Keys.SHORT_BREAK_MINUTES] ?: 5,
            longBreakMinutes = prefs[Keys.LONG_BREAK_MINUTES] ?: 15,
            sessionsBeforeLongBreak = prefs[Keys.SESSIONS_BEFORE_LONG_BREAK] ?: 4,
            dailyGoalMinutes = prefs[Keys.DAILY_GOAL_MINUTES] ?: 120,
            autoStartBreaks = prefs[Keys.AUTO_START_BREAKS] ?: false,
            autoStartFocus = prefs[Keys.AUTO_START_FOCUS] ?: false,
            soundEnabled = prefs[Keys.SOUND_ENABLED] ?: true,
            vibrationEnabled = prefs[Keys.VIBRATION_ENABLED] ?: true,
            themeMode = prefs[Keys.THEME_MODE]?.let {
                runCatching { ThemeMode.valueOf(it) }.getOrNull()
            } ?: ThemeMode.DARK
        )
    }

    suspend fun getPreferences(): UserPreferences = userPreferencesFlow.first()

    suspend fun updateUserName(name: String) {
        context.dataStore.edit { it[Keys.USER_NAME] = name.trim().ifEmpty { "Scholar" } }
    }

    suspend fun updateFocusDuration(minutes: Int) {
        context.dataStore.edit { it[Keys.FOCUS_MINUTES] = minutes.coerceIn(1, 120) }
    }

    suspend fun updateShortBreakDuration(minutes: Int) {
        context.dataStore.edit { it[Keys.SHORT_BREAK_MINUTES] = minutes.coerceIn(1, 45) }
    }

    suspend fun updateLongBreakDuration(minutes: Int) {
        context.dataStore.edit { it[Keys.LONG_BREAK_MINUTES] = minutes.coerceIn(5, 60) }
    }

    suspend fun updateSessionsBeforeLongBreak(count: Int) {
        context.dataStore.edit { it[Keys.SESSIONS_BEFORE_LONG_BREAK] = count.coerceIn(2, 8) }
    }

    suspend fun updateDailyGoalMinutes(minutes: Int) {
        context.dataStore.edit { it[Keys.DAILY_GOAL_MINUTES] = minutes.coerceIn(15, 720) }
    }

    suspend fun updateAutoStartBreaks(enabled: Boolean) {
        context.dataStore.edit { it[Keys.AUTO_START_BREAKS] = enabled }
    }

    suspend fun updateAutoStartFocus(enabled: Boolean) {
        context.dataStore.edit { it[Keys.AUTO_START_FOCUS] = enabled }
    }

    suspend fun updateSoundEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.SOUND_ENABLED] = enabled }
    }

    suspend fun updateVibrationEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.VIBRATION_ENABLED] = enabled }
    }

    suspend fun updateThemeMode(mode: ThemeMode) {
        context.dataStore.edit { it[Keys.THEME_MODE] = mode.name }
    }

    suspend fun saveTimerState(state: TimerState) {
        context.dataStore.edit { prefs ->
            prefs[Keys.TIMER_MODE] = state.mode.name
            prefs[Keys.TIMER_STATUS] = state.status.name
            prefs[Keys.TIMER_REMAINING_SECONDS] = state.remainingSeconds
            prefs[Keys.TIMER_TOTAL_SECONDS] = state.totalSeconds
            if (state.selectedSubjectId != null) {
                prefs[Keys.TIMER_SELECTED_SUBJECT_ID] = state.selectedSubjectId
            } else {
                prefs.remove(Keys.TIMER_SELECTED_SUBJECT_ID)
            }
            prefs[Keys.TIMER_COMPLETED_CYCLES] = state.completedCyclesInRound
            prefs[Keys.TIMER_SESSION_START_MS] = state.sessionStartEpochMs
            prefs[Keys.TIMER_TARGET_END_MS] = state.targetEndEpochMs
        }
    }

    suspend fun restoreTimerState(): TimerState {
        val prefs = context.dataStore.data.first()
        val mode = prefs[Keys.TIMER_MODE]?.let {
            runCatching { TimerMode.valueOf(it) }.getOrNull()
        } ?: TimerMode.FOCUS
        val status = prefs[Keys.TIMER_STATUS]?.let {
            runCatching { TimerStatus.valueOf(it) }.getOrNull()
        } ?: TimerStatus.IDLE
        val total = prefs[Keys.TIMER_TOTAL_SECONDS] ?: ((prefs[Keys.FOCUS_MINUTES] ?: 25) * 60)
        val remaining = prefs[Keys.TIMER_REMAINING_SECONDS] ?: total
        val subjectId = prefs[Keys.TIMER_SELECTED_SUBJECT_ID]
        val cycles = prefs[Keys.TIMER_COMPLETED_CYCLES] ?: 0
        val startMs = prefs[Keys.TIMER_SESSION_START_MS] ?: 0L
        val targetEndMs = prefs[Keys.TIMER_TARGET_END_MS] ?: 0L

        return TimerState(
            mode = mode,
            status = status,
            remainingSeconds = remaining.coerceAtLeast(0),
            totalSeconds = total.coerceAtLeast(1),
            selectedSubjectId = subjectId,
            completedCyclesInRound = cycles,
            sessionStartEpochMs = startMs,
            targetEndEpochMs = targetEndMs
        )
    }
}
