package com.example.data

import androidx.room.withTransaction
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

data class IncrementResult(
    val updatedProgress: DuroodProgressEntity,
    val reachedTarget: Boolean
)

data class AppPreferences(
    val activeDuroodId: String = DuroodCatalog.items.first().id,
    val vibrationEnabled: Boolean = true,
    val notificationEnabled: Boolean = true
)

class TasbeehRepository(
    private val dao: TasbeehDao,
    private val db: TasbeehDatabase? = null,
    private val clockMillis: () -> Long = { System.currentTimeMillis() }
) {
    val allProgress: Flow<Map<String, DuroodProgressEntity>> =
        dao.observeAllProgress().map { list -> list.associateBy { it.duroodId } }

    val history: Flow<List<CountHistoryEntity>> = dao.observeHistory()

    val totalCount: Flow<Long> = dao.observeTotalCounts()

    val totalSessions: Flow<Int> = dao.observeTotalSessions()

    val recentDailyStats: Flow<List<DailyStatsEntity>> = dao.observeRecentDailyStats()

    val preferences: Flow<AppPreferences> = dao.observePreferences().map { list ->
        val map = list.associateBy({ it.key }, { it.value })
        AppPreferences(
            activeDuroodId = map[PrefKeys.ACTIVE_DUROOD_ID]
                ?.takeIf { id -> DuroodCatalog.items.any { it.id == id } }
                ?: DuroodCatalog.items.first().id,
            vibrationEnabled = map[PrefKeys.VIBRATION_ENABLED]?.toBooleanStrictOrNull() ?: true,
            notificationEnabled = map[PrefKeys.NOTIFICATION_ENABLED]?.toBooleanStrictOrNull() ?: true
        )
    }

    fun observeTodayCount(): Flow<Long> =
        dao.observeDailyStats(todayKey()).map { it?.count ?: 0L }

    suspend fun ensureSeeded() {
        val now = clockMillis()
        val defaults = DuroodCatalog.items.map { item ->
            DuroodProgressEntity(
                duroodId = item.id,
                currentCount = 0,
                targetCount = item.defaultTarget,
                intervalSeconds = item.defaultIntervalSeconds,
                completedSessions = 0,
                totalLifetimeCount = 0L,
                lastUpdatedMillis = now
            )
        }
        dao.insertProgressIfMissing(defaults)
        if (dao.getPreference(PrefKeys.ACTIVE_DUROOD_ID) == null) {
            dao.upsertPreference(AppPreferenceEntity(PrefKeys.ACTIVE_DUROOD_ID, DuroodCatalog.items.first().id))
        }
    }

    suspend fun setActiveDurood(duroodId: String) {
        dao.upsertPreference(AppPreferenceEntity(PrefKeys.ACTIVE_DUROOD_ID, duroodId))
    }

    suspend fun setVibrationEnabled(enabled: Boolean) {
        dao.upsertPreference(AppPreferenceEntity(PrefKeys.VIBRATION_ENABLED, enabled.toString()))
    }

    suspend fun setNotificationEnabled(enabled: Boolean) {
        dao.upsertPreference(AppPreferenceEntity(PrefKeys.NOTIFICATION_ENABLED, enabled.toString()))
    }

    suspend fun updateTarget(duroodId: String, target: Int) {
        val safeTarget = target.coerceAtLeast(1)
        val current = getOrCreateProgress(duroodId)
        dao.upsertProgress(
            current.copy(
                targetCount = safeTarget,
                lastUpdatedMillis = clockMillis()
            )
        )
    }

    suspend fun updateInterval(duroodId: String, intervalSeconds: Float) {
        val safeInterval = intervalSeconds.coerceIn(MIN_INTERVAL_SECONDS, MAX_INTERVAL_SECONDS)
        val rounded = kotlin.math.round(safeInterval * 10f) / 10f
        val current = getOrCreateProgress(duroodId)
        dao.upsertProgress(
            current.copy(
                intervalSeconds = rounded,
                lastUpdatedMillis = clockMillis()
            )
        )
    }

    suspend fun resetCurrentCount(duroodId: String) {
        val current = getOrCreateProgress(duroodId)
        dao.upsertProgress(
            current.copy(
                currentCount = 0,
                lastUpdatedMillis = clockMillis()
            )
        )
    }

    suspend fun deleteHistoryEntry(id: Long) {
        dao.deleteHistoryById(id)
    }

    suspend fun incrementCount(duroodId: String): IncrementResult {
        val work: suspend () -> IncrementResult = {
            val now = clockMillis()
            val key = dateKeyFor(now)
            val catalogItem = DuroodCatalog.findById(duroodId)
            val current = getOrCreateProgress(duroodId)

            val newCount = current.currentCount + 1
            val reachedTarget = newCount == current.targetCount
            val updatedProgress = current.copy(
                currentCount = newCount,
                completedSessions = current.completedSessions + if (reachedTarget) 1 else 0,
                totalLifetimeCount = current.totalLifetimeCount + 1L,
                lastUpdatedMillis = now
            )
            dao.upsertProgress(updatedProgress)

            val daily = dao.getDailyStats(key) ?: DailyStatsEntity(dateKey = key)
            dao.upsertDailyStats(
                daily.copy(
                    count = daily.count + 1L,
                    sessionsCompleted = daily.sessionsCompleted + if (reachedTarget) 1 else 0
                )
            )

            if (reachedTarget) {
                dao.insertHistory(
                    CountHistoryEntity(
                        duroodId = catalogItem.id,
                        duroodTitle = catalogItem.titleEn,
                        reference = catalogItem.reference,
                        countCompleted = newCount,
                        targetCount = current.targetCount,
                        intervalSeconds = current.intervalSeconds,
                        dateKey = key,
                        completedAtMillis = now
                    )
                )
            }

            IncrementResult(updatedProgress = updatedProgress, reachedTarget = reachedTarget)
        }
        return if (db != null) db.withTransaction { work() } else work()
    }

    fun todayKey(): String = dateKeyFor(clockMillis())

    fun lastSevenDateKeys(): List<String> {
        val cal = Calendar.getInstance()
        cal.timeInMillis = clockMillis()
        val keys = mutableListOf<String>()
        val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        for (i in 6 downTo 0) {
            val c = cal.clone() as Calendar
            c.add(Calendar.DAY_OF_YEAR, -i)
            keys.add(fmt.format(c.time))
        }
        return keys
    }

    private suspend fun getOrCreateProgress(duroodId: String): DuroodProgressEntity {
        val existing = dao.getProgress(duroodId)
        if (existing != null) return existing
        val item = DuroodCatalog.findById(duroodId)
        val created = DuroodProgressEntity(
            duroodId = item.id,
            currentCount = 0,
            targetCount = item.defaultTarget,
            intervalSeconds = item.defaultIntervalSeconds,
            completedSessions = 0,
            totalLifetimeCount = 0L,
            lastUpdatedMillis = clockMillis()
        )
        dao.upsertProgress(created)
        return created
    }

    companion object {
        const val MIN_INTERVAL_SECONDS = 0.2f
        const val MAX_INTERVAL_SECONDS = 60.0f

        fun dateKeyFor(millis: Long): String {
            val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
            return fmt.format(Date(millis))
        }
    }
}
