package com.focusx.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.focusx.app.data.local.entity.StudySessionEntity
import com.focusx.app.data.local.entity.SubjectEntity
import com.focusx.app.data.model.SubjectSummary
import com.focusx.app.data.repository.FocusXRepository
import com.focusx.app.util.DateTimeUtils
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.temporal.TemporalAdjusters

data class SubjectsUiState(
    val summaries: List<SubjectSummary> = emptyList(),
    val rawSubjects: List<SubjectEntity> = emptyList(),
    val sessionsBySubject: Map<Long, List<StudySessionEntity>> = emptyMap()
)

class SubjectsViewModel(
    private val repository: FocusXRepository
) : ViewModel() {

    val uiState: StateFlow<SubjectsUiState> = combine(
        repository.allSubjects,
        repository.focusSessions
    ) { subjects, sessions ->
        val startOfWeek = LocalDate.now().with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
        val weekKeys = (0..6).map { DateTimeUtils.dateKeyFor(startOfWeek.plusDays(it.toLong())) }.toSet()

        val grouped = sessions.filter { it.subjectId != null }.groupBy { it.subjectId!! }

        val summaries = subjects.map { subject ->
            val subSessions = grouped[subject.id].orEmpty()
            val totalSecs = subSessions.sumOf { it.actualDurationSeconds }
            val weeklySecs = subSessions.filter { it.dateKey in weekKeys }.sumOf { it.actualDurationSeconds }
            SubjectSummary(
                id = subject.id,
                name = subject.name,
                colorHex = subject.colorHex,
                weeklyTargetMinutes = subject.weeklyTargetMinutes,
                totalMinutes = totalSecs / 60,
                weeklyMinutes = weeklySecs / 60,
                sessionCount = subSessions.size
            )
        }

        SubjectsUiState(
            summaries = summaries,
            rawSubjects = subjects,
            sessionsBySubject = grouped
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = SubjectsUiState()
    )

    fun createSubject(name: String, colorHex: Long, weeklyTargetMinutes: Int) {
        if (name.isBlank()) return
        viewModelScope.launch {
            repository.insertSubject(name, colorHex, weeklyTargetMinutes)
        }
    }

    fun updateSubject(subject: SubjectEntity) {
        if (subject.name.isBlank()) return
        viewModelScope.launch {
            repository.updateSubject(subject)
        }
    }

    fun deleteSubject(subject: SubjectEntity) {
        viewModelScope.launch {
            repository.deleteSubject(subject)
        }
    }
}
