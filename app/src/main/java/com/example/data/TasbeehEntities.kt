package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "durood_progress")
data class DuroodProgressEntity(
    @PrimaryKey val duroodId: String,
    val currentCount: Int = 0,
    val targetCount: Int = 100,
    val intervalSeconds: Float = 3.0f,
    val completedSessions: Int = 0,
    val totalLifetimeCount: Long = 0L,
    val lastUpdatedMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "count_history")
data class CountHistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val duroodId: String,
    val duroodTitle: String,
    val reference: String,
    val countCompleted: Int,
    val targetCount: Int,
    val intervalSeconds: Float,
    val dateKey: String,
    val completedAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "daily_stats")
data class DailyStatsEntity(
    @PrimaryKey val dateKey: String,
    val count: Long = 0L,
    val sessionsCompleted: Int = 0
)

@Entity(tableName = "app_preferences")
data class AppPreferenceEntity(
    @PrimaryKey val key: String,
    val value: String
)

object PrefKeys {
    const val ACTIVE_DUROOD_ID = "active_durood_id"
    const val VIBRATION_ENABLED = "vibration_enabled"
    const val NOTIFICATION_ENABLED = "notification_enabled"
}
