package com.focusx.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "study_sessions")
data class StudySessionEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val subjectId: Long?,
    val subjectNameSnapshot: String,
    val subjectColorSnapshot: Long,
    val mode: String, // FOCUS, SHORT_BREAK, LONG_BREAK
    val plannedDurationMinutes: Int,
    val actualDurationSeconds: Int,
    val startedAt: Long,
    val completedAt: Long,
    val dateKey: String // yyyy-MM-dd
)
