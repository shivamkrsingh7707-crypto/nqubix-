package com.focusx.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.focusx.app.data.local.entity.StudySessionEntity
import com.focusx.app.data.local.entity.SubjectEntity
import com.focusx.app.data.repository.FocusXRepository
import com.focusx.app.util.DateTimeUtils
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate

enum class HistoryDateFilter(val label: String) {
    ALL("All Time"),
    TODAY("Today"),
    WEEK("This Week"),
    MONTH("This Month")
}

data class HistoryUiState(
    val dateFilter: HistoryDateFilter = HistoryDateFilter.ALL,
    val selectedSubjectId: Long? = null,
    val subjects: List<SubjectEntity> = emptyList(),
    val groupedSessions: Map<String, List<StudySessionEntity>> = emptyMap(),
    val todaySummaryMinutes: Int = 0,
    val weekSummaryMinutes: Int = 0,
    val filteredCount: Int = 0
)

class HistoryViewModel(
    private val repository: FocusXRepository
) : ViewModel() {

    private val dateFilter = MutableStateFlow(HistoryDateFilter.ALL)
    private val subjectFilter = MutableStateFlow<Long?>(null)

    val uiState: StateFlow<HistoryUiState> = combine(
        dateFilter,
        subjectFilter,
        repository.focusSessions,
        repository.allSubjects
    ) { dFilter, subjId, sessions, subjects ->
        val today = LocalDate.now()
        val todayKey = DateTimeUtils.dateKeyFor(today)
        val weekKeys = (0..6).map { DateTimeUtils.dateKeyFor(today.minusDays(it.toLong())) }.toSet()
        val monthKeys = (0..29).map { DateTimeUtils.dateKeyFor(today.minusDays(it.toLong())) }.toSet()

        val todayMinutes = sessions.filter { it.dateKey == todayKey }.sumOf { it.actualDurationSeconds } / 60
        val weekMinutes = sessions.filter { it.dateKey in weekKeys }.sumOf { it.actualDurationSeconds } / 60

        val filtered = sessions.filter { session ->
            val matchesDate = when (dFilter) {
                HistoryDateFilter.ALL -> true
                HistoryDateFilter.TODAY -> session.dateKey == todayKey
                HistoryDateFilter.WEEK -> session.dateKey in weekKeys
                HistoryDateFilter.MONTH -> session.dateKey in monthKeys
            }
            val matchesSubject = subjId == null || session.subjectId == subjId
            matchesDate && matchesSubject
        }

        HistoryUiState(
            dateFilter = dFilter,
            selectedSubjectId = subjId,
            subjects = subjects,
            groupedSessions = filtered.groupBy { it.dateKey },
            todaySummaryMinutes = todayMinutes,
            weekSummaryMinutes = weekMinutes,
            filteredCount = filtered.size
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = HistoryUiState()
    )

    fun setDateFilter(filter: HistoryDateFilter) {
        dateFilter.value = filter
    }

    fun setSubjectFilter(subjectId: Long?) {
        subjectFilter.value = subjectId
    }

    fun deleteSession(session: StudySessionEntity) {
        viewModelScope.launch {
            repository.deleteSession(session)
        }
    }
}
