package com.focusx.app.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.focusx.app.data.local.entity.StudySessionEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface StudySessionDao {
    @Query("SELECT * FROM study_sessions ORDER BY completedAt DESC")
    fun observeAllSessions(): Flow<List<StudySessionEntity>>

    @Query("SELECT * FROM study_sessions WHERE mode = 'FOCUS' ORDER BY completedAt DESC")
    fun observeFocusSessions(): Flow<List<StudySessionEntity>>

    @Query("SELECT * FROM study_sessions WHERE subjectId = :subjectId AND mode = 'FOCUS' ORDER BY completedAt DESC")
    fun observeSessionsForSubject(subjectId: Long): Flow<List<StudySessionEntity>>

    @Query("SELECT * FROM study_sessions WHERE dateKey = :dateKey AND mode = 'FOCUS' ORDER BY completedAt DESC")
    fun observeFocusSessionsForDate(dateKey: String): Flow<List<StudySessionEntity>>

    @Query("SELECT COALESCE(SUM(actualDurationSeconds), 0) FROM study_sessions WHERE dateKey = :dateKey AND mode = 'FOCUS'")
    fun observeFocusSecondsForDate(dateKey: String): Flow<Int>

    @Query("SELECT COUNT(*) FROM study_sessions WHERE dateKey = :dateKey AND mode = 'FOCUS'")
    fun observeFocusCountForDate(dateKey: String): Flow<Int>

    @Query("SELECT DISTINCT dateKey FROM study_sessions WHERE mode = 'FOCUS' ORDER BY dateKey DESC")
    fun observeDistinctFocusDateKeys(): Flow<List<String>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSession(session: StudySessionEntity): Long

    @Delete
    suspend fun deleteSession(session: StudySessionEntity)
}
