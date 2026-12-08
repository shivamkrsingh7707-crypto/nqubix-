package com.focusx.app.service

import android.content.Context
import android.content.Intent
import androidx.core.content.ContextCompat
import com.focusx.app.data.model.TimerMode
import com.focusx.app.data.model.TimerState
import com.focusx.app.data.model.TimerStatus
import com.focusx.app.data.model.UserPreferences
import com.focusx.app.data.repository.FocusXRepository
import com.focusx.app.util.FeedbackManager
import com.focusx.app.util.NotificationHelper
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class TimerController(
    private val appContext: Context,
    private val repository: FocusXRepository
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var tickerJob: Job? = null

    private val _timerState = MutableStateFlow(TimerState())
    val timerState: StateFlow<TimerState> = _timerState.asStateFlow()

    private var cachedPrefs: UserPreferences = UserPreferences()
    private var cachedSubjectName: String? = null

    init {
        scope.launch {
            repository.userPreferences.collect { prefs ->
                cachedPrefs = prefs
                val current = _timerState.value
                if (current.status == TimerStatus.IDLE) {
                    val newTotal = durationForMode(current.mode, prefs) * 60
                    if (newTotal != current.totalSeconds) {
                        val updated = current.copy(
                            remainingSeconds = newTotal,
                            totalSeconds = newTotal
                        )
                        _timerState.value = updated
                        repository.saveTimerState(updated)
                    }
                }
            }
        }

        scope.launch {
            runCatching { restoreState() }
        }
    }

    private suspend fun restoreState() {
        val prefs = repository.getPreferences()
        cachedPrefs = prefs
        val restored = repository.restoreTimerState()
        val subject = restored.selectedSubjectId?.let { repository.getSubjectById(it) }
        cachedSubjectName = subject?.name

        if (restored.status == TimerStatus.RUNNING && restored.targetEndEpochMs > 0L) {
            val now = System.currentTimeMillis()
            val diffSeconds = ((restored.targetEndEpochMs - now) / 1000L).toInt()
            if (diffSeconds > 0) {
                _timerState.value = restored.copy(remainingSeconds = diffSeconds)
                startForegroundService()
                startTicker()
            } else {
                // Timer finished while app/process was dead
                _timerState.value = restored.copy(remainingSeconds = 0, status = TimerStatus.IDLE)
                onSessionFinished(restored)
            }
        } else {
            _timerState.value = restored
        }
    }

    fun selectSubject(subjectId: Long?, subjectName: String?) {
        cachedSubjectName = subjectName
        val updated = _timerState.value.copy(selectedSubjectId = subjectId)
        _timerState.value = updated
        scope.launch { repository.saveTimerState(updated) }
    }

    fun switchMode(mode: TimerMode) {
        if (_timerState.value.status == TimerStatus.RUNNING) return
        val total = durationForMode(mode, cachedPrefs) * 60
        val updated = _timerState.value.copy(
            mode = mode,
            status = TimerStatus.IDLE,
            remainingSeconds = total,
            totalSeconds = total,
            sessionStartEpochMs = 0L,
            targetEndEpochMs = 0L
        )
        _timerState.value = updated
        scope.launch { repository.saveTimerState(updated) }
    }

    fun startOrResume() {
        val current = _timerState.value
        if (current.status == TimerStatus.RUNNING) return

        val now = System.currentTimeMillis()
        val startMs = if (current.status == TimerStatus.IDLE || current.sessionStartEpochMs == 0L) {
            now
        } else {
            current.sessionStartEpochMs
        }
        val targetEndMs = now + (current.remainingSeconds * 1000L)

        val updated = current.copy(
            status = TimerStatus.RUNNING,
            sessionStartEpochMs = startMs,
            targetEndEpochMs = targetEndMs
        )
        _timerState.value = updated
        if (cachedPrefs.vibrationEnabled) {
            FeedbackManager.vibrateLightTick(appContext)
        }
        scope.launch { repository.saveTimerState(updated) }
        startForegroundService()
        startTicker()
    }

    fun pause() {
        val current = _timerState.value
        if (current.status != TimerStatus.RUNNING) return
        tickerJob?.cancel()

        val updated = current.copy(
            status = TimerStatus.PAUSED,
            targetEndEpochMs = 0L
        )
        _timerState.value = updated
        if (cachedPrefs.vibrationEnabled) {
            FeedbackManager.vibrateLightTick(appContext)
        }
        scope.launch { repository.saveTimerState(updated) }
        updateServiceNotification()
    }

    fun reset() {
        tickerJob?.cancel()
        val current = _timerState.value
        val total = durationForMode(current.mode, cachedPrefs) * 60
        val updated = current.copy(
            status = TimerStatus.IDLE,
            remainingSeconds = total,
            totalSeconds = total,
            sessionStartEpochMs = 0L,
            targetEndEpochMs = 0L
        )
        _timerState.value = updated
        scope.launch { repository.saveTimerState(updated) }
        stopForegroundService()
    }

    fun skipToNextMode() {
        tickerJob?.cancel()
        val current = _timerState.value
        val nextMode = determineNextMode(current.mode, current.completedCyclesInRound, cachedPrefs)
        val nextTotal = durationForMode(nextMode, cachedPrefs) * 60
        val updated = current.copy(
            mode = nextMode,
            status = TimerStatus.IDLE,
            remainingSeconds = nextTotal,
            totalSeconds = nextTotal,
            sessionStartEpochMs = 0L,
            targetEndEpochMs = 0L
        )
        _timerState.value = updated
        scope.launch { repository.saveTimerState(updated) }
        stopForegroundService()
    }

    private fun startTicker() {
        tickerJob?.cancel()
        tickerJob = scope.launch {
            while (true) {
                delay(500L)
                val current = _timerState.value
                if (current.status != TimerStatus.RUNNING) break

                val now = System.currentTimeMillis()
                val remaining = ((current.targetEndEpochMs - now + 999L) / 1000L).toInt()
                if (remaining <= 0) {
                    onSessionFinished(current)
                    break
                } else if (remaining != current.remainingSeconds) {
                    val updated = current.copy(remainingSeconds = remaining)
                    _timerState.value = updated
                    updateServiceNotification()
                }
            }
        }
    }

    private fun onSessionFinished(finishedState: TimerState) {
        tickerJob?.cancel()
        val now = System.currentTimeMillis()
        val prefs = cachedPrefs

        if (prefs.soundEnabled) FeedbackManager.playCompletionChime(appContext)
        if (prefs.vibrationEnabled) FeedbackManager.vibrateCompletion(appContext)

        NotificationHelper.showSessionCompleteNotification(
            appContext,
            finishedState.mode,
            cachedSubjectName
        )

        val newCycleCount = if (finishedState.mode == TimerMode.FOCUS) {
            finishedState.completedCyclesInRound + 1
        } else if (finishedState.mode == TimerMode.LONG_BREAK) {
            0
        } else {
            finishedState.completedCyclesInRound
        }

        val nextMode = determineNextMode(finishedState.mode, finishedState.completedCyclesInRound, prefs)
        val nextTotal = durationForMode(nextMode, prefs) * 60

        val shouldAutoStart = when (nextMode) {
            TimerMode.SHORT_BREAK, TimerMode.LONG_BREAK -> prefs.autoStartBreaks
            TimerMode.FOCUS -> prefs.autoStartFocus
        }

        scope.launch {
            repository.recordCompletedSession(
                subjectId = finishedState.selectedSubjectId,
                mode = finishedState.mode.name,
                plannedDurationMinutes = finishedState.totalSeconds / 60,
                actualDurationSeconds = finishedState.totalSeconds,
                startedAt = if (finishedState.sessionStartEpochMs > 0L) finishedState.sessionStartEpochMs else now - (finishedState.totalSeconds * 1000L),
                completedAt = now
            )

            val nextState = TimerState(
                mode = nextMode,
                status = if (shouldAutoStart) TimerStatus.RUNNING else TimerStatus.IDLE,
                remainingSeconds = nextTotal,
                totalSeconds = nextTotal,
                selectedSubjectId = finishedState.selectedSubjectId,
                completedCyclesInRound = newCycleCount,
                sessionStartEpochMs = if (shouldAutoStart) now else 0L,
                targetEndEpochMs = if (shouldAutoStart) now + (nextTotal * 1000L) else 0L
            )
            _timerState.value = nextState
            repository.saveTimerState(nextState)

            if (shouldAutoStart) {
                startForegroundService()
                startTicker()
            } else {
                stopForegroundService()
            }
        }
    }

    private fun determineNextMode(
        currentMode: TimerMode,
        completedCyclesBefore: Int,
        prefs: UserPreferences
    ): TimerMode {
        return when (currentMode) {
            TimerMode.FOCUS -> {
                val updatedCycles = completedCyclesBefore + 1
                if (updatedCycles >= prefs.sessionsBeforeLongBreak) {
                    TimerMode.LONG_BREAK
                } else {
                    TimerMode.SHORT_BREAK
                }
            }
            TimerMode.SHORT_BREAK, TimerMode.LONG_BREAK -> TimerMode.FOCUS
        }
    }

    private fun durationForMode(mode: TimerMode, prefs: UserPreferences): Int {
        return when (mode) {
            TimerMode.FOCUS -> prefs.focusDurationMinutes
            TimerMode.SHORT_BREAK -> prefs.shortBreakMinutes
            TimerMode.LONG_BREAK -> prefs.longBreakMinutes
        }
    }

    private fun startForegroundService() {
        val intent = Intent(appContext, FocusTimerService::class.java).apply {
            action = FocusTimerService.ACTION_START_FOREGROUND
        }
        ContextCompat.startForegroundService(appContext, intent)
    }

    private fun updateServiceNotification() {
        val state = _timerState.value
        val notification = NotificationHelper.buildTimerNotification(
            appContext,
            state.mode,
            state.status,
            state.remainingSeconds,
            cachedSubjectName
        )
        val manager = appContext.getSystemService(Context.NOTIFICATION_SERVICE) as android.app.NotificationManager
        manager.notify(NotificationHelper.TIMER_NOTIFICATION_ID, notification)
    }

    private fun stopForegroundService() {
        val intent = Intent(appContext, FocusTimerService::class.java).apply {
            action = FocusTimerService.ACTION_STOP_FOREGROUND
        }
        runCatching { appContext.startService(intent) }
    }

    fun getCurrentSubjectName(): String? = cachedSubjectName
}
