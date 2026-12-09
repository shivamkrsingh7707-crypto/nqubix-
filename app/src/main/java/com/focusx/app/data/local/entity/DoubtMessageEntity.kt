package com.focusx.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "doubt_messages")
data class DoubtMessageEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val channel: String,
    val authorName: String,
    val isMe: Boolean,
    val message: String,
    val isSolved: Boolean = false,
    val timestamp: Long = System.currentTimeMillis()
)
