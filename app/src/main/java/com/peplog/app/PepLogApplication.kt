package com.peplog.app

import android.app.Application
import androidx.hilt.work.HiltWorkerFactory
import androidx.work.Configuration
import com.peplog.app.core.analytics.worker.AnalyticsWorkerScheduler
import com.peplog.app.feature.inventory.notification.InventoryNotificationScheduler
import com.peplog.app.feature.log.notification.DoseReminderScheduler
import com.peplog.app.logging.CrashReportingTree
import dagger.hilt.android.HiltAndroidApp
import timber.log.Timber
import javax.inject.Inject

@HiltAndroidApp
class PepLogApplication : Application(), Configuration.Provider {

    @Inject
    lateinit var workerFactory: HiltWorkerFactory

    @Inject
    lateinit var analyticsWorkerScheduler: AnalyticsWorkerScheduler

    @Inject
    lateinit var inventoryNotificationScheduler: InventoryNotificationScheduler

    @Inject
    lateinit var doseReminderScheduler: DoseReminderScheduler

    override val workManagerConfiguration: Configuration
        get() = Configuration.Builder()
            .setWorkerFactory(workerFactory)
            .build()

    override fun onCreate() {
        super.onCreate()
        if (BuildConfig.DEBUG) {
            Timber.plant(Timber.DebugTree())
        } else {
            Timber.plant(CrashReportingTree())
        }

        // Schedule nightly precomputation of analytics summaries
        analyticsWorkerScheduler.scheduleNightlyRecompute()
        inventoryNotificationScheduler.scheduleDailyCheck()
        doseReminderScheduler.schedule()
    }
}
