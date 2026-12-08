package com.focusx.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "reminders")
data class ReminderEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val title: String,
    val hour: Int,
    val minute: Int,
    val daysOfWeekMask: Int = 0b1111111, // Mon=1 .. Sun=64
    val isEnabled: Boolean = true,
    val createdAt: Long = System.currentTimeMillis()
)
