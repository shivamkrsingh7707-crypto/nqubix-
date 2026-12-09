package com.focusx.app.data.model

enum class TimerMode(val label: String) {
    FOCUS("Focus"),
    SHORT_BREAK("Short Break"),
    LONG_BREAK("Long Break")
}

enum class TimerStatus {
    IDLE,
    RUNNING,
    PAUSED
}

enum class ThemeMode(val label: String) {
    DARK("Dark"),
    LIGHT("Light"),
    SYSTEM("System")
}

enum class StatsPeriod(val label: String) {
    DAILY("Daily"),
    WEEKLY("Weekly"),
    MONTHLY("Monthly")
}

data class TimerState(
    val mode: TimerMode = TimerMode.FOCUS,
    val status: TimerStatus = TimerStatus.IDLE,
    val remainingSeconds: Int = 25 * 60,
    val totalSeconds: Int = 25 * 60,
    val selectedSubjectId: Long? = null,
    val completedCyclesInRound: Int = 0,
    val sessionStartEpochMs: Long = 0L,
    val targetEndEpochMs: Long = 0L
) {
    val progress: Float
        get() = if (totalSeconds > 0) {
            1f - (remainingSeconds.toFloat() / totalSeconds.toFloat()).coerceIn(0f, 1f)
        } else 0f
}

data class UserPreferences(
    val userName: String = "Scholar",
    val focusDurationMinutes: Int = 25,
    val shortBreakMinutes: Int = 5,
    val longBreakMinutes: Int = 15,
    val sessionsBeforeLongBreak: Int = 4,
    val dailyGoalMinutes: Int = 120,
    val autoStartBreaks: Boolean = false,
    val autoStartFocus: Boolean = false,
    val soundEnabled: Boolean = true,
    val vibrationEnabled: Boolean = true,
    val themeMode: ThemeMode = ThemeMode.DARK
)

data class SubjectSummary(
    val id: Long,
    val name: String,
    val colorHex: Long,
    val weeklyTargetMinutes: Int,
    val totalMinutes: Int,
    val weeklyMinutes: Int,
    val sessionCount: Int
)

data class DailyStudyPoint(
    val dateKey: String,
    val dayLabel: String,
    val focusMinutes: Int,
    val sessionCount: Int
)

data class SubjectDistributionItem(
    val subjectId: Long?,
    val subjectName: String,
    val colorHex: Long,
    val totalMinutes: Int,
    val percentage: Float
)


enum class ChapterStage(val label: String, val weight: Float) {
    READ("Read", 0.2f),
    NOTE("Note", 0.4f),
    PRACTICE("Practice", 0.65f),
    REVISE("Revise", 0.85f),
    DONE("Done", 1.0f);

    fun next(): ChapterStage {
        val entries = ChapterStage.entries
        return entries[(ordinal + 1) % entries.size]
    }
}
