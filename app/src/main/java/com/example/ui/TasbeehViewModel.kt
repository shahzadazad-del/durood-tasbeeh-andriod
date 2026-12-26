package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.AppPreferences
import com.example.data.CountHistoryEntity
import com.example.data.DailyStatsEntity
import com.example.data.DuroodCatalog
import com.example.data.DuroodItem
import com.example.data.DuroodProgressEntity
import com.example.data.TasbeehRepository
import com.example.notifications.FeedbackPerformer
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.math.roundToLong

enum class AutoTimerStatus {
    IDLE,
    RUNNING,
    PAUSED
}

data class DailyBarPoint(
    val dateKey: String,
    val count: Long,
    val isToday: Boolean
)

data class CompletionEvent(
    val duroodTitle: String,
    val duroodArabic: String,
    val reference: String,
    val countCompleted: Int
)

data class TasbeehUiState(
    val isReady: Boolean = false,
    val catalog: List<DuroodItem> = DuroodCatalog.items,
    val activeDurood: DuroodItem = DuroodCatalog.items.first(),
    val progressMap: Map<String, DuroodProgressEntity> = emptyMap(),
    val activeProgress: DuroodProgressEntity = DuroodProgressEntity(
        duroodId = DuroodCatalog.items.first().id,
        currentCount = 0,
        targetCount = DuroodCatalog.items.first().defaultTarget,
        intervalSeconds = DuroodCatalog.items.first().defaultIntervalSeconds
    ),
    val timerStatus: AutoTimerStatus = AutoTimerStatus.IDLE,
    val todayCount: Long = 0L,
    val totalCount: Long = 0L,
    val totalSessions: Int = 0,
    val recentDailyBars: List<DailyBarPoint> = emptyList(),
    val history: List<CountHistoryEntity> = emptyList(),
    val preferences: AppPreferences = AppPreferences(),
    val completionEvent: CompletionEvent? = null,
    val beadStepTrigger: Long = 0L,
    val intervalProgressFraction: Float = 0f
)

class TasbeehViewModel(
    private val repository: TasbeehRepository,
    private val feedback: FeedbackPerformer
) : ViewModel() {

    private val _timerStatus = MutableStateFlow(AutoTimerStatus.IDLE)
    private val _completionEvent = MutableStateFlow<CompletionEvent?>(null)
    private val _beadStepTrigger = MutableStateFlow(0L)
    private val _intervalProgress = MutableStateFlow(0f)

    private val _uiState = MutableStateFlow(TasbeehUiState())
    val uiState: StateFlow<TasbeehUiState> = _uiState.asStateFlow()

    private var autoJob: Job? = null

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
        }
        observeDataStreams()
    }

    private fun observeDataStreams() {
        val coreFlow = combine(
            repository.preferences,
            repository.allProgress,
            repository.observeTodayCount(),
            repository.totalCount,
            repository.totalSessions
        ) { prefs, progressMap, today, total, sessions ->
            CoreSnapshot(prefs, progressMap, today, total, sessions)
        }

        val statsFlow = combine(
            repository.recentDailyStats,
            repository.history,
            _timerStatus,
            _completionEvent,
            _beadStepTrigger
        ) { dailyList, history, timerStatus, completion, step ->
            StatsSnapshot(dailyList, history, timerStatus, completion, step)
        }

        viewModelScope.launch {
            combine(coreFlow, statsFlow, _intervalProgress) { core, stats, intervalFrac ->
                val activeDurood = DuroodCatalog.findById(core.prefs.activeDuroodId)
                val activeProgress = core.progressMap[activeDurood.id] ?: DuroodProgressEntity(
                    duroodId = activeDurood.id,
                    currentCount = 0,
                    targetCount = activeDurood.defaultTarget,
                    intervalSeconds = activeDurood.defaultIntervalSeconds
                )
                val todayKey = repository.todayKey()
                val dailyLookup = stats.dailyList.associateBy { it.dateKey }
                val bars = repository.lastSevenDateKeys().map { key ->
                    DailyBarPoint(
                        dateKey = key,
                        count = dailyLookup[key]?.count ?: 0L,
                        isToday = key == todayKey
                    )
                }

                TasbeehUiState(
                    isReady = true,
                    catalog = DuroodCatalog.items,
                    activeDurood = activeDurood,
                    progressMap = core.progressMap,
                    activeProgress = activeProgress,
                    timerStatus = stats.timerStatus,
                    todayCount = core.today,
                    totalCount = core.total,
                    totalSessions = core.sessions,
                    recentDailyBars = bars,
                    history = stats.history,
                    preferences = core.prefs,
                    completionEvent = stats.completion,
                    beadStepTrigger = stats.step,
                    intervalProgressFraction = intervalFrac
                )
            }.collect { newState ->
                _uiState.value = newState
            }
        }
    }

    fun selectDurood(duroodId: String) {
        if (_uiState.value.activeDurood.id == duroodId) return
        stopAutoInternal(AutoTimerStatus.IDLE)
        viewModelScope.launch {
            repository.setActiveDurood(duroodId)
        }
    }

    fun incrementManual() {
        val activeId = _uiState.value.activeDurood.id
        viewModelScope.launch {
            performSingleIncrement(activeId)
        }
    }

    fun startAuto() {
        val current = _uiState.value
        if (_timerStatus.value == AutoTimerStatus.RUNNING) return
        if (current.activeProgress.currentCount >= current.activeProgress.targetCount &&
            current.activeProgress.targetCount > 0
        ) {
            // If already at target, start a fresh round automatically so Start always works smoothly
            viewModelScope.launch {
                repository.resetCurrentCount(current.activeDurood.id)
                launchAutoLoop()
            }
            return
        }
        launchAutoLoop()
    }

    fun pauseAuto() {
        if (_timerStatus.value == AutoTimerStatus.RUNNING) {
            stopAutoInternal(AutoTimerStatus.PAUSED)
        }
    }

    fun resumeAuto() {
        if (_timerStatus.value == AutoTimerStatus.PAUSED) {
            launchAutoLoop()
        }
    }

    fun resetCurrent() {
        stopAutoInternal(AutoTimerStatus.IDLE)
        _completionEvent.value = null
        val activeId = _uiState.value.activeDurood.id
        viewModelScope.launch {
            repository.resetCurrentCount(activeId)
        }
    }

    fun startNextRoundAfterCompletion() {
        _completionEvent.value = null
        stopAutoInternal(AutoTimerStatus.IDLE)
        val activeId = _uiState.value.activeDurood.id
        viewModelScope.launch {
            repository.resetCurrentCount(activeId)
        }
    }

    fun dismissCompletionEvent() {
        _completionEvent.value = null
    }

    fun updateTarget(target: Int) {
        if (target <= 0) return
        val activeId = _uiState.value.activeDurood.id
        viewModelScope.launch {
            repository.updateTarget(activeId, target)
        }
    }

    fun updateIntervalSeconds(seconds: Float) {
        val clamped = seconds.coerceIn(
            TasbeehRepository.MIN_INTERVAL_SECONDS,
            TasbeehRepository.MAX_INTERVAL_SECONDS
        )
        val activeId = _uiState.value.activeDurood.id
        val wasRunning = _timerStatus.value == AutoTimerStatus.RUNNING
        viewModelScope.launch {
            repository.updateInterval(activeId, clamped)
            if (wasRunning) {
                stopAutoInternal(AutoTimerStatus.IDLE)
                launchAutoLoop()
            }
        }
    }

    fun setVibrationEnabled(enabled: Boolean) {
        viewModelScope.launch {
            repository.setVibrationEnabled(enabled)
        }
    }

    fun setNotificationEnabled(enabled: Boolean) {
        viewModelScope.launch {
            repository.setNotificationEnabled(enabled)
        }
    }

    fun deleteHistoryEntry(id: Long) {
        viewModelScope.launch {
            repository.deleteHistoryEntry(id)
        }
    }

    private fun launchAutoLoop() {
        autoJob?.cancel()
        _timerStatus.value = AutoTimerStatus.RUNNING
        _intervalProgress.value = 0f
        _uiState.update { it.copy(timerStatus = AutoTimerStatus.RUNNING, intervalProgressFraction = 0f) }

        autoJob = viewModelScope.launch {
            while (_timerStatus.value == AutoTimerStatus.RUNNING) {
                val state = _uiState.value
                val intervalMs = (state.activeProgress.intervalSeconds
                    .coerceIn(
                        TasbeehRepository.MIN_INTERVAL_SECONDS,
                        TasbeehRepository.MAX_INTERVAL_SECONDS
                    ) * 1000f).roundToLong().coerceAtLeast(200L)

                // Smooth progress pulse slices while keeping exact timing
                val stepMs = when {
                    intervalMs <= 400L -> intervalMs
                    intervalMs <= 2000L -> 50L
                    else -> 100L
                }
                var elapsed = 0L
                while (elapsed < intervalMs && _timerStatus.value == AutoTimerStatus.RUNNING) {
                    val waitMs = (intervalMs - elapsed).coerceAtMost(stepMs)
                    delay(waitMs)
                    elapsed += waitMs
                    _intervalProgress.value = (elapsed.toFloat() / intervalMs.toFloat()).coerceIn(0f, 1f)
                }

                if (_timerStatus.value != AutoTimerStatus.RUNNING) break

                val latestId = _uiState.value.activeDurood.id
                val reachedTarget = performSingleIncrement(latestId)
                _intervalProgress.value = 0f
                if (reachedTarget) {
                    stopAutoInternal(AutoTimerStatus.IDLE)
                    break
                }
            }
        }
    }

    private suspend fun performSingleIncrement(duroodId: String): Boolean {
        val result = repository.incrementCount(duroodId)
        _beadStepTrigger.update { it + 1L }
        _uiState.update {
            it.copy(
                activeProgress = if (it.activeDurood.id == duroodId) result.updatedProgress else it.activeProgress,
                beadStepTrigger = _beadStepTrigger.value
            )
        }
        val prefs = _uiState.value.preferences
        val durood = DuroodCatalog.findById(duroodId)

        if (result.reachedTarget) {
            feedback.onTargetCompleted(
                duroodTitle = durood.titleEn,
                targetCount = result.updatedProgress.targetCount,
                vibrationEnabled = prefs.vibrationEnabled,
                notificationEnabled = prefs.notificationEnabled
            )
            _completionEvent.value = CompletionEvent(
                duroodTitle = durood.titleEn,
                duroodArabic = durood.arabicText,
                reference = durood.reference,
                countCompleted = result.updatedProgress.currentCount
            )
        } else {
            feedback.onCountTick(prefs.vibrationEnabled)
        }
        return result.reachedTarget
    }

    private fun stopAutoInternal(newStatus: AutoTimerStatus) {
        autoJob?.cancel()
        autoJob = null
        _timerStatus.value = newStatus
        _intervalProgress.value = 0f
        _uiState.update { it.copy(timerStatus = newStatus, intervalProgressFraction = 0f) }
    }

    override fun onCleared() {
        autoJob?.cancel()
        super.onCleared()
    }

    private data class CoreSnapshot(
        val prefs: AppPreferences,
        val progressMap: Map<String, DuroodProgressEntity>,
        val today: Long,
        val total: Long,
        val sessions: Int
    )

    private data class StatsSnapshot(
        val dailyList: List<DailyStatsEntity>,
        val history: List<CountHistoryEntity>,
        val timerStatus: AutoTimerStatus,
        val completion: CompletionEvent?,
        val step: Long
    )

    class Factory(
        private val repository: TasbeehRepository,
        private val feedback: FeedbackPerformer
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return TasbeehViewModel(repository, feedback) as T
        }
    }
}
