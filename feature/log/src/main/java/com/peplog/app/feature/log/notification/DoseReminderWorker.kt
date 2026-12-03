package com.peplog.app.feature.log.notification

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.peplog.app.core.model.DoseStatus
import com.peplog.app.core.model.repository.LogRepository
import com.peplog.app.core.model.repository.ProtocolRepository
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import kotlinx.coroutines.flow.first
import timber.log.Timber

/** WorkManager-backed dose reminder; it deliberately remains inexact and battery-light. */
@HiltWorker
class DoseReminderWorker @AssistedInject constructor(
    @Assisted appContext: Context,
    @Assisted workerParams: WorkerParameters,
    private val logRepository: LogRepository,
    private val protocolRepository: ProtocolRepository,
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result = try {
        val now = System.currentTimeMillis()
        protocolRepository.renewDoseSchedules(now)
        val activeCompounds = protocolRepository.getActiveProtocols().first()
            .flatMap { it.compounds }
            .filter { it.isActive }
            .map { it.id }
            .toSet()
        val candidates = logRepository.getDoseLogs((now - REMINDER_WINDOW_MS).coerceAtLeast(0L), now + REMINDER_WINDOW_MS)
            .first()
        val doses = selectReminderDoses(candidates, activeCompounds, now)
        DoseReminderHelper.checkAndNotify(applicationContext, doses)
        Result.success()
    } catch (error: Exception) {
        if (error is kotlinx.coroutines.CancellationException) throw error
        Timber.e(error, "Dose reminder worker failed")
        if (runAttemptCount < 3) Result.retry() else Result.failure()
    }

    companion object {
        const val WORK_NAME = "dose_reminder_periodic_check"
        const val BOOTSTRAP_WORK_NAME = "dose_reminder_bootstrap_check"
    }
}

internal const val REMINDER_WINDOW_MS = 30L * 60L * 1000L

internal fun selectReminderDoses(
    candidates: List<com.peplog.app.core.model.DoseLog>,
    activeCompounds: Set<String>,
    now: Long,
) = candidates.filter {
    it.status == DoseStatus.PENDING && it.protocolCompoundId in activeCompounds &&
        it.scheduledTime in (now - REMINDER_WINDOW_MS).coerceAtLeast(0L)..(now + REMINDER_WINDOW_MS)
}
