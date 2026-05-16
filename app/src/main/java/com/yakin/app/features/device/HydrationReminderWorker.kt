package com.yakin.app.features.device

import android.content.Context
import android.content.SharedPreferences
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.yakin.app.R
import com.yakin.app.core.constants.NotificationConstants
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject

@HiltWorker
class HydrationReminderWorker @AssistedInject constructor(
    @Assisted private val context: Context,
    @Assisted workerParams: WorkerParameters,
    private val prefs: SharedPreferences,
) : CoroutineWorker(context, workerParams) {

    override suspend fun doWork(): Result {
        val userId = prefs.getString("current_user_id", null) ?: return Result.success()
        val enabled = prefs.getBoolean("hydration_reminders_enabled", true)
        if (!enabled) return Result.success()

        val notification = NotificationCompat.Builder(context, NotificationConstants.CHANNEL_GENERAL)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle("Su İçme Vakti")
            .setContentText("Bir bardak su içmeyi unutmayın.")
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .build()

        NotificationManagerCompat.from(context).notify(
            NotificationConstants.NOTIFICATION_ID_HYDRATION,
            notification,
        )
        return Result.success()
    }
}
