package com.focusx.app.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.focusx.app.data.local.dao.ReminderDao
import com.focusx.app.data.local.dao.StudySessionDao
import com.focusx.app.data.local.dao.SubjectDao
import com.focusx.app.data.local.entity.ReminderEntity
import com.focusx.app.data.local.entity.StudySessionEntity
import com.focusx.app.data.local.entity.SubjectEntity

@Database(
    entities = [
        SubjectEntity::class,
        StudySessionEntity::class,
        ReminderEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class FocusXDatabase : RoomDatabase() {
    abstract fun subjectDao(): SubjectDao
    abstract fun studySessionDao(): StudySessionDao
    abstract fun reminderDao(): ReminderDao

    companion object {
        @Volatile
        private var INSTANCE: FocusXDatabase? = null

        fun getInstance(context: Context): FocusXDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    FocusXDatabase::class.java,
                    "focusx_database"
                )
                    .addCallback(SeedDatabaseCallback())
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }

    private class SeedDatabaseCallback : Callback() {
        override fun onCreate(db: SupportSQLiteDatabase) {
            super.onCreate(db)
            val now = System.currentTimeMillis()
            db.execSQL(
                "INSERT INTO subjects (name, colorHex, weeklyTargetMinutes, createdAt) VALUES " +
                    "('Mathematics', ${0xFF4ADE80L}, 300, $now)," +
                    "('Computer Science', ${0xFF22D3EEL}, 360, ${now + 1})," +
                    "('Physics', ${0xFFFACC15L}, 240, ${now + 2})," +
                    "('Literature', ${0xFFFB7185L}, 180, ${now + 3})"
            )
        }
    }
}
