package com.focusx.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.focusx.app.data.model.DailyStudyPoint
import com.focusx.app.data.model.StatsPeriod
import com.focusx.app.data.model.SubjectDistributionItem
import com.focusx.app.data.model.UserPreferences
import com.focusx.app.data.repository.FocusXRepository
import com.focusx.app.util.DateTimeUtils
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import java.time.LocalDate

data class StatisticsUiState(
    val selectedPeriod: StatsPeriod = StatsPeriod.WEEKLY,
    val totalFocusMinutes: Int = 0,
    val completedSessions: Int = 0,
    val currentStreak: Int = 0,
    val bestStreak: Int = 0,
    val todayMinutes: Int = 0,
    val dailyGoalMinutes: Int = 120,
    val weeklyPoints: List<DailyStudyPoint> = emptyList(),
    val subjectDistribution: List<SubjectDistributionItem> = emptyList(),
    val averageSessionMinutes: Int = 0
)

class StatisticsViewModel(
    private val repository: FocusXRepository
) : ViewModel() {

    private val selectedPeriod = MutableStateFlow(StatsPeriod.WEEKLY)

    val uiState: StateFlow<StatisticsUiState> = combine(
        selectedPeriod,
        repository.focusSessions,
        repository.userPreferences,
        repository.observeCurrentStreak(),
        repository.observeBestStreak()
    ) { period, sessions, prefs, streak, bestStreak ->
        val today = LocalDate.now()
        val todayKey = DateTimeUtils.dateKeyFor(today)

        val periodDateKeys = when (period) {
            StatsPeriod.DAILY -> setOf(todayKey)
            StatsPeriod.WEEKLY -> (0..6).map { DateTimeUtils.dateKeyFor(today.minusDays(it.toLong())) }.toSet()
            StatsPeriod.MONTHLY -> (0..29).map { DateTimeUtils.dateKeyFor(today.minusDays(it.toLong())) }.toSet()
        }

        val filtered = sessions.filter { it.dateKey in periodDateKeys }
        val totalMinutes = filtered.sumOf { it.actualDurationSeconds } / 60
        val sessionCount = filtered.size
        val todayMins = sessions.filter { it.dateKey == todayKey }.sumOf { it.actualDurationSeconds } / 60

        val weeklyPoints = (6 downTo 0).map { offset ->
            val date = today.minusDays(offset.toLong())
            val key = DateTimeUtils.dateKeyFor(date)
            val daySessions = sessions.filter { it.dateKey == key }
            DailyStudyPoint(
                dateKey = key,
                dayLabel = DateTimeUtils.shortDayLabel(date),
                focusMinutes = daySessions.sumOf { it.actualDurationSeconds } / 60,
                sessionCount = daySessions.size
            )
        }

        val distribution = filtered
            .groupBy { it.subjectNameSnapshot to it.subjectColorSnapshot }
            .map { (key, list) ->
                val mins = list.sumOf { it.actualDurationSeconds } / 60
                SubjectDistributionItem(
                    subjectId = list.firstOrNull()?.subjectId,
                    subjectName = key.first,
                    colorHex = key.second,
                    totalMinutes = mins,
                    percentage = if (totalMinutes > 0) mins.toFloat() / totalMinutes.toFloat() else 0f
                )
            }
            .sortedByDescending { it.totalMinutes }

        StatisticsUiState(
            selectedPeriod = period,
            totalFocusMinutes = totalMinutes,
            completedSessions = sessionCount,
            currentStreak = streak,
            bestStreak = bestStreak,
            todayMinutes = todayMins,
            dailyGoalMinutes = (prefs as UserPreferences).dailyGoalMinutes,
            weeklyPoints = weeklyPoints,
            subjectDistribution = distribution,
            averageSessionMinutes = if (sessionCount > 0) totalMinutes / sessionCount else 0
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = StatisticsUiState()
    )

    fun selectPeriod(period: StatsPeriod) {
        selectedPeriod.value = period
    }
}
