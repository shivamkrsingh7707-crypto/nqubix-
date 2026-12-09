package com.focusx.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "exams")
data class ExamEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val title: String,
    val subjectId: Long?,
    val subjectNameSnapshot: String,
    val subjectColorSnapshot: Long,
    val examDateKey: String, // yyyy-MM-dd
    val targetScore: Int = 90,
    val latestMockScore: Int = 0,
    val createdAt: Long = System.currentTimeMillis()
)
