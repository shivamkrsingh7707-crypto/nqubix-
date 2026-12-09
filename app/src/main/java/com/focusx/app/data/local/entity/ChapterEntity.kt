package com.focusx.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "chapters")
data class ChapterEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val subjectId: Long,
    val title: String,
    val stage: String = "READ", // READ, NOTE, PRACTICE, REVISE, DONE
    val isHighPriority: Boolean = false,
    val updatedAt: Long = System.currentTimeMillis()
)
