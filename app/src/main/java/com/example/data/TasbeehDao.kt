package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface TasbeehDao {

    @Query("SELECT * FROM durood_progress")
    fun observeAllProgress(): Flow<List<DuroodProgressEntity>>

    @Query("SELECT * FROM durood_progress WHERE duroodId = :duroodId LIMIT 1")
    suspend fun getProgress(duroodId: String): DuroodProgressEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProgress(progress: DuroodProgressEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertProgressIfMissing(progress: List<DuroodProgressEntity>)

    @Query("SELECT * FROM count_history ORDER BY completedAtMillis DESC")
    fun observeHistory(): Flow<List<CountHistoryEntity>>

    @Insert
    suspend fun insertHistory(entry: CountHistoryEntity): Long

    @Query("DELETE FROM count_history WHERE id = :id")
    suspend fun deleteHistoryById(id: Long)

    @Query("SELECT * FROM daily_stats WHERE dateKey = :dateKey LIMIT 1")
    suspend fun getDailyStats(dateKey: String): DailyStatsEntity?

    @Query("SELECT * FROM daily_stats WHERE dateKey = :dateKey LIMIT 1")
    fun observeDailyStats(dateKey: String): Flow<DailyStatsEntity?>

    @Query("SELECT * FROM daily_stats ORDER BY dateKey DESC LIMIT 7")
    fun observeRecentDailyStats(): Flow<List<DailyStatsEntity>>

    @Query("SELECT COALESCE(SUM(count), 0) FROM daily_stats")
    fun observeTotalCounts(): Flow<Long>

    @Query("SELECT COALESCE(SUM(sessionsCompleted), 0) FROM daily_stats")
    fun observeTotalSessions(): Flow<Int>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDailyStats(stats: DailyStatsEntity)

    @Query("SELECT * FROM app_preferences")
    fun observePreferences(): Flow<List<AppPreferenceEntity>>

    @Query("SELECT value FROM app_preferences WHERE key = :key LIMIT 1")
    suspend fun getPreference(key: String): String?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPreference(pref: AppPreferenceEntity)
}
