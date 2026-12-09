package com.focusx.app.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.focusx.app.data.local.dao.ChapterDao
import com.focusx.app.data.local.dao.DoubtMessageDao
import com.focusx.app.data.local.dao.ExamDao
import com.focusx.app.data.local.dao.NoteDao
import com.focusx.app.data.local.dao.ReminderDao
import com.focusx.app.data.local.dao.StudySessionDao
import com.focusx.app.data.local.dao.SubjectDao
import com.focusx.app.data.local.entity.ChapterEntity
import com.focusx.app.data.local.entity.DoubtMessageEntity
import com.focusx.app.data.local.entity.ExamEntity
import com.focusx.app.data.local.entity.NoteEntity
import com.focusx.app.data.local.entity.ReminderEntity
import com.focusx.app.data.local.entity.StudySessionEntity
import com.focusx.app.data.local.entity.SubjectEntity

@Database(
    entities = [
        SubjectEntity::class,
        StudySessionEntity::class,
        ReminderEntity::class,
        ChapterEntity::class,
        ExamEntity::class,
        NoteEntity::class,
        DoubtMessageEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class FocusXDatabase : RoomDatabase() {
    abstract fun subjectDao(): SubjectDao
    abstract fun studySessionDao(): StudySessionDao
    abstract fun reminderDao(): ReminderDao
    abstract fun chapterDao(): ChapterDao
    abstract fun examDao(): ExamDao
    abstract fun noteDao(): NoteDao
    abstract fun doubtMessageDao(): DoubtMessageDao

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
                    .fallbackToDestructiveMigration()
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
                "INSERT INTO subjects (id, name, colorHex, weeklyTargetMinutes, createdAt) VALUES " +
                    "(1, 'Mathematics', ${0xFF4ADE80L}, 300, $now)," +
                    "(2, 'Computer Science', ${0xFF22D3EEL}, 360, ${now + 1})," +
                    "(3, 'Physics', ${0xFFFACC15L}, 240, ${now + 2})," +
                    "(4, 'Literature', ${0xFFFB7185L}, 180, ${now + 3})"
            )
            db.execSQL(
                "INSERT INTO chapters (subjectId, title, stage, isHighPriority, updatedAt) VALUES " +
                    "(1, 'Differential Calculus', 'PRACTICE', 1, $now)," +
                    "(1, 'Linear Algebra & Matrices', 'NOTE', 0, $now)," +
                    "(2, 'Data Structures & Trees', 'REVISE', 1, $now)," +
                    "(2, 'Dynamic Programming', 'READ', 1, $now)," +
                    "(3, 'Electromagnetism', 'DONE', 0, $now)"
            )
            db.execSQL(
                "INSERT INTO doubt_messages (channel, authorName, isMe, message, isSolved, timestamp) VALUES " +
                    "('Mathematics', 'Riya (Peer)', 0, 'Tip: For integration by parts, use LIATE rule to pick u quickly!', 1, $now)," +
                    "('Computer Science', 'Aarav (Peer)', 0, 'Anyone revising Graph BFS/DFS tonight? Drop your doubts here.', 0, ${now + 1000})"
            )
        }
    }
}
