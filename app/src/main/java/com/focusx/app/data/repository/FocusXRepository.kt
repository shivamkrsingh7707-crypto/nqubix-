package com.focusx.app.data.repository

import com.focusx.app.data.local.FocusXDatabase
import com.focusx.app.data.local.entity.ReminderEntity
import com.focusx.app.data.local.entity.StudySessionEntity
import com.focusx.app.data.local.entity.ChapterEntity
import com.focusx.app.data.local.entity.DoubtMessageEntity
import com.focusx.app.data.local.entity.ExamEntity
import com.focusx.app.data.local.entity.NoteEntity
import com.focusx.app.data.local.entity.SubjectEntity
import com.focusx.app.data.model.ThemeMode
import com.focusx.app.data.model.TimerState
import com.focusx.app.data.model.UserPreferences
import com.focusx.app.data.preferences.UserPreferencesRepository
import com.focusx.app.util.DateTimeUtils
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class FocusXRepository(
    private val database: FocusXDatabase,
    val preferences: UserPreferencesRepository
) {
    private val subjectDao = database.subjectDao()
    private val sessionDao = database.studySessionDao()
    private val reminderDao = database.reminderDao()
    private val chapterDao = database.chapterDao()
    private val examDao = database.examDao()
    private val noteDao = database.noteDao()
    private val doubtDao = database.doubtMessageDao()

    val allSubjects: Flow<List<SubjectEntity>> = subjectDao.observeAllSubjects()
    val allSessions: Flow<List<StudySessionEntity>> = sessionDao.observeAllSessions()
    val focusSessions: Flow<List<StudySessionEntity>> = sessionDao.observeFocusSessions()
    val allReminders: Flow<List<ReminderEntity>> = reminderDao.observeAllReminders()
    val allChapters: Flow<List<ChapterEntity>> = chapterDao.observeAllChapters()
    val allExams: Flow<List<ExamEntity>> = examDao.observeAllExams()
    val allNotes: Flow<List<NoteEntity>> = noteDao.observeAllNotes()
    val allDoubtMessages: Flow<List<DoubtMessageEntity>> = doubtDao.observeAllMessages()
    val userPreferences: Flow<UserPreferences> = preferences.userPreferencesFlow

    fun observeTodayFocusSeconds(): Flow<Int> =
        sessionDao.observeFocusSecondsForDate(DateTimeUtils.todayKey())

    fun observeTodayFocusCount(): Flow<Int> =
        sessionDao.observeFocusCountForDate(DateTimeUtils.todayKey())

    fun observeCurrentStreak(): Flow<Int> =
        sessionDao.observeDistinctFocusDateKeys().map { DateTimeUtils.calculateStreak(it) }

    fun observeBestStreak(): Flow<Int> =
        sessionDao.observeDistinctFocusDateKeys().map { DateTimeUtils.calculateBestStreak(it) }

    fun observeSessionsForSubject(subjectId: Long): Flow<List<StudySessionEntity>> =
        sessionDao.observeSessionsForSubject(subjectId)

    suspend fun getSubjectById(id: Long): SubjectEntity? = subjectDao.getSubjectById(id)

    suspend fun insertSubject(name: String, colorHex: Long, weeklyTargetMinutes: Int): Long {
        return subjectDao.insertSubject(
            SubjectEntity(
                name = name.trim(),
                colorHex = colorHex,
                weeklyTargetMinutes = weeklyTargetMinutes
            )
        )
    }

    suspend fun updateSubject(subject: SubjectEntity) = subjectDao.updateSubject(subject)

    suspend fun deleteSubject(subject: SubjectEntity) = subjectDao.deleteSubject(subject)

    suspend fun recordCompletedSession(
        subjectId: Long?,
        mode: String,
        plannedDurationMinutes: Int,
        actualDurationSeconds: Int,
        startedAt: Long,
        completedAt: Long
    ) {
        val subject = subjectId?.let { subjectDao.getSubjectById(it) }
        sessionDao.insertSession(
            StudySessionEntity(
                subjectId = subject?.id,
                subjectNameSnapshot = subject?.name ?: "General Study",
                subjectColorSnapshot = subject?.colorHex ?: 0xFF4ADE80,
                mode = mode,
                plannedDurationMinutes = plannedDurationMinutes,
                actualDurationSeconds = actualDurationSeconds,
                startedAt = startedAt,
                completedAt = completedAt,
                dateKey = DateTimeUtils.todayKey()
            )
        )
    }

    suspend fun deleteSession(session: StudySessionEntity) = sessionDao.deleteSession(session)

    suspend fun getEnabledReminders(): List<ReminderEntity> = reminderDao.getEnabledReminders()

    suspend fun getReminderById(id: Long): ReminderEntity? = reminderDao.getReminderById(id)

    suspend fun insertReminder(reminder: ReminderEntity): Long = reminderDao.insertReminder(reminder)

    suspend fun updateReminder(reminder: ReminderEntity) = reminderDao.updateReminder(reminder)

    suspend fun deleteReminder(reminder: ReminderEntity) = reminderDao.deleteReminder(reminder)

    suspend fun saveTimerState(state: TimerState) = preferences.saveTimerState(state)

    suspend fun restoreTimerState(): TimerState = preferences.restoreTimerState()

    suspend fun getPreferences(): UserPreferences = preferences.getPreferences()

    suspend fun updateUserName(name: String) = preferences.updateUserName(name)
    suspend fun updateFocusDuration(minutes: Int) = preferences.updateFocusDuration(minutes)
    suspend fun updateShortBreakDuration(minutes: Int) = preferences.updateShortBreakDuration(minutes)
    suspend fun updateLongBreakDuration(minutes: Int) = preferences.updateLongBreakDuration(minutes)
    suspend fun updateSessionsBeforeLongBreak(count: Int) = preferences.updateSessionsBeforeLongBreak(count)
    suspend fun updateDailyGoalMinutes(minutes: Int) = preferences.updateDailyGoalMinutes(minutes)
    suspend fun updateAutoStartBreaks(enabled: Boolean) = preferences.updateAutoStartBreaks(enabled)
    suspend fun updateAutoStartFocus(enabled: Boolean) = preferences.updateAutoStartFocus(enabled)
    suspend fun updateSoundEnabled(enabled: Boolean) = preferences.updateSoundEnabled(enabled)
    suspend fun updateVibrationEnabled(enabled: Boolean) = preferences.updateVibrationEnabled(enabled)
    suspend fun updateThemeMode(mode: ThemeMode) = preferences.updateThemeMode(mode)

    // Chapters
    suspend fun insertChapter(chapter: ChapterEntity) = chapterDao.insertChapter(chapter)
    suspend fun updateChapter(chapter: ChapterEntity) = chapterDao.updateChapter(chapter)
    suspend fun deleteChapter(chapter: ChapterEntity) = chapterDao.deleteChapter(chapter)

    // Exams
    suspend fun insertExam(exam: ExamEntity) = examDao.insertExam(exam)
    suspend fun updateExam(exam: ExamEntity) = examDao.updateExam(exam)
    suspend fun deleteExam(exam: ExamEntity) = examDao.deleteExam(exam)

    // Notes
    suspend fun insertNote(note: NoteEntity) = noteDao.insertNote(note)
    suspend fun updateNote(note: NoteEntity) = noteDao.updateNote(note)
    suspend fun deleteNote(note: NoteEntity) = noteDao.deleteNote(note)

    // Doubt Chat
    suspend fun insertDoubtMessage(msg: DoubtMessageEntity) = doubtDao.insertMessage(msg)
    suspend fun updateDoubtMessage(msg: DoubtMessageEntity) = doubtDao.updateMessage(msg)
    suspend fun deleteDoubtMessage(msg: DoubtMessageEntity) = doubtDao.deleteMessage(msg)
}
