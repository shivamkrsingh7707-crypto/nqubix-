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
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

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
                    .addCallback(SeedDatabaseCallback(context.applicationContext))
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }

    private class SeedDatabaseCallback(
        private val context: Context
    ) : Callback() {
        override fun onCreate(db: SupportSQLiteDatabase) {
            super.onCreate(db)
            CoroutineScope(Dispatchers.IO).launch {
                val database = getInstance(context)
                if (database.subjectDao().getSubjectCount() == 0) {
                    database.subjectDao().insertAll(
                        listOf(
                            SubjectEntity(
                                name = "Mathematics",
                                colorHex = 0xFF4ADE80,
                                weeklyTargetMinutes = 300
                            ),
                            SubjectEntity(
                                name = "Computer Science",
                                colorHex = 0xFF22D3EE,
                                weeklyTargetMinutes = 360
                            ),
                            SubjectEntity(
                                name = "Physics",
                                colorHex = 0xFFFACC15,
                                weeklyTargetMinutes = 240
                            ),
                            SubjectEntity(
                                name = "Literature",
                                colorHex = 0xFFFB7185,
                                weeklyTargetMinutes = 180
                            )
                        )
                    )
                }
            }
        }
    }
}
