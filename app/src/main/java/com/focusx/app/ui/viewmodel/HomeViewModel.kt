package com.focusx.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.focusx.app.data.local.entity.SubjectEntity
import com.focusx.app.data.model.TimerMode
import com.focusx.app.data.model.TimerState
import com.focusx.app.data.model.UserPreferences
import com.focusx.app.data.repository.FocusXRepository
import com.focusx.app.service.TimerController
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

data class HomeUiState(
    val timerState: TimerState = TimerState(),
    val subjects: List<SubjectEntity> = emptyList(),
    val preferences: UserPreferences = UserPreferences(),
    val todayFocusMinutes: Int = 0,
    val todayCompletedSessions: Int = 0,
    val currentStreak: Int = 0
)

class HomeViewModel(
    private val repository: FocusXRepository,
    private val timerController: TimerController
) : ViewModel() {

    val uiState: StateFlow<HomeUiState> = combine(
        combine(
            timerController.timerState,
            repository.allSubjects,
            repository.userPreferences
        ) { timer, subjects, prefs -> Triple(timer, subjects, prefs) },
        combine(
            repository.observeTodayFocusSeconds(),
            repository.observeTodayFocusCount(),
            repository.observeCurrentStreak()
        ) { secs, count, streak -> Triple(secs, count, streak) }
    ) { (timer, subjects, prefs), (todaySecs, todayCount, streak) ->
        HomeUiState(
            timerState = timer,
            subjects = subjects,
            preferences = prefs,
            todayFocusMinutes = todaySecs / 60,
            todayCompletedSessions = todayCount,
            currentStreak = streak
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = HomeUiState()
    )

    fun selectSubject(subject: SubjectEntity?) {
        timerController.selectSubject(subject?.id, subject?.name)
    }

    fun switchMode(mode: TimerMode) {
        timerController.switchMode(mode)
    }

    fun startOrResume() = timerController.startOrResume()

    fun pause() = timerController.pause()

    fun reset() = timerController.reset()

    fun skipToNextMode() = timerController.skipToNextMode()
}
