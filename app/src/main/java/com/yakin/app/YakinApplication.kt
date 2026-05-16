package com.yakin.app

import android.app.Application
import androidx.hilt.work.HiltWorkerFactory
import androidx.work.Configuration
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.yakin.app.core.services.FirestoreSyncManager
import com.yakin.app.features.appointments.AppointmentReminderWorker
import com.yakin.app.features.device.DeviceStatusWorker
import com.yakin.app.features.device.HydrationReminderWorker
import com.yakin.app.features.device.InactivityWorker
import com.yakin.app.features.medication.MedicationReminderWorker
import com.yakin.app.features.notifications.NotificationChannelManager
import dagger.hilt.android.HiltAndroidApp
import java.util.concurrent.TimeUnit
import javax.inject.Inject

@HiltAndroidApp
class YakinApplication : Application(), Configuration.Provider {

    @Inject lateinit var workerFactory: HiltWorkerFactory
    @Inject lateinit var notificationChannelManager: NotificationChannelManager
    @Inject lateinit var firestoreSyncManager: FirestoreSyncManager

    override fun onCreate() {
        super.onCreate()
        notificationChannelManager.createAllChannels()
        scheduleBackgroundWorkers()
        firestoreSyncManager.start()
    }

    private fun scheduleBackgroundWorkers() {
        val wm = WorkManager.getInstance(this)

        wm.enqueueUniquePeriodicWork(
            "medication_reminders",
            ExistingPeriodicWorkPolicy.KEEP,
            PeriodicWorkRequestBuilder<MedicationReminderWorker>(15, TimeUnit.MINUTES).build(),
        )

        wm.enqueueUniquePeriodicWork(
            "device_status",
            ExistingPeriodicWorkPolicy.KEEP,
            PeriodicWorkRequestBuilder<DeviceStatusWorker>(15, TimeUnit.MINUTES).build(),
        )

        wm.enqueueUniquePeriodicWork(
            "inactivity_check",
            ExistingPeriodicWorkPolicy.KEEP,
            PeriodicWorkRequestBuilder<InactivityWorker>(60, TimeUnit.MINUTES).build(),
        )

        wm.enqueueUniquePeriodicWork(
            "hydration_reminder",
            ExistingPeriodicWorkPolicy.KEEP,
            PeriodicWorkRequestBuilder<HydrationReminderWorker>(2, TimeUnit.HOURS).build(),
        )

        wm.enqueueUniquePeriodicWork(
            "appointment_reminder",
            ExistingPeriodicWorkPolicy.KEEP,
            PeriodicWorkRequestBuilder<AppointmentReminderWorker>(60, TimeUnit.MINUTES).build(),
        )
    }

    override val workManagerConfiguration: Configuration
        get() = Configuration.Builder()
            .setWorkerFactory(workerFactory)
            .setMinimumLoggingLevel(android.util.Log.INFO)
            .build()
}
