package com.focusx.app.ui.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.focusx.app.data.local.entity.ReminderEntity
import com.focusx.app.data.model.ThemeMode
import com.focusx.app.data.model.UserPreferences
import com.focusx.app.data.repository.FocusXRepository
import com.focusx.app.util.AlarmScheduler
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class SettingsUiState(
    val preferences: UserPreferences = UserPreferences(),
    val reminders: List<ReminderEntity> = emptyList()
)

class SettingsViewModel(
    private val appContext: Context,
    private val repository: FocusXRepository
) : ViewModel() {

    val uiState: StateFlow<SettingsUiState> = combine(
        repository.userPreferences,
        repository.allReminders
    ) { prefs, reminders ->
        SettingsUiState(preferences = prefs, reminders = reminders)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = SettingsUiState()
    )

    fun updateUserName(name: String) = viewModelScope.launch { repository.updateUserName(name) }
    fun updateThemeMode(mode: ThemeMode) = viewModelScope.launch { repository.updateThemeMode(mode) }
    fun updateFocusDuration(mins: Int) = viewModelScope.launch { repository.updateFocusDuration(mins) }
    fun updateShortBreakDuration(mins: Int) = viewModelScope.launch { repository.updateShortBreakDuration(mins) }
    fun updateLongBreakDuration(mins: Int) = viewModelScope.launch { repository.updateLongBreakDuration(mins) }
    fun updateSessionsBeforeLongBreak(count: Int) = viewModelScope.launch { repository.updateSessionsBeforeLongBreak(count) }
    fun updateDailyGoalMinutes(mins: Int) = viewModelScope.launch { repository.updateDailyGoalMinutes(mins) }
    fun updateSoundEnabled(enabled: Boolean) = viewModelScope.launch { repository.updateSoundEnabled(enabled) }
    fun updateVibrationEnabled(enabled: Boolean) = viewModelScope.launch { repository.updateVibrationEnabled(enabled) }
    fun updateAutoStartBreaks(enabled: Boolean) = viewModelScope.launch { repository.updateAutoStartBreaks(enabled) }
    fun updateAutoStartFocus(enabled: Boolean) = viewModelScope.launch { repository.updateAutoStartFocus(enabled) }

    fun addReminder(title: String, hour: Int, minute: Int, daysMask: Int) {
        viewModelScope.launch {
            val cleanTitle = title.trim().ifEmpty { "Study Session" }
            val entity = ReminderEntity(
                title = cleanTitle,
                hour = hour,
                minute = minute,
                daysOfWeekMask = daysMask,
                isEnabled = true
            )
            val newId = repository.insertReminder(entity)
            AlarmScheduler.scheduleReminder(appContext, entity.copy(id = newId))
        }
    }

    fun toggleReminder(reminder: ReminderEntity, enabled: Boolean) {
        viewModelScope.launch {
            val updated = reminder.copy(isEnabled = enabled)
            repository.updateReminder(updated)
            AlarmScheduler.scheduleReminder(appContext, updated)
        }
    }

    fun deleteReminder(reminder: ReminderEntity) {
        viewModelScope.launch {
            AlarmScheduler.cancelReminder(appContext, reminder.id)
            repository.deleteReminder(reminder)
        }
    }
}
