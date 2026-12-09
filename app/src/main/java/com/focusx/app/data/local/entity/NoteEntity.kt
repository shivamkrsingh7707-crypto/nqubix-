package com.focusx.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "notes")
data class NoteEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val subjectId: Long?,
    val subjectNameSnapshot: String,
    val subjectColorSnapshot: Long,
    val title: String,
    val content: String,
    val tag: String = "Summary",
    val updatedAt: Long = System.currentTimeMillis()
)
