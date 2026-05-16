package com.yakin.app.features.device

import android.content.Context
import android.content.SharedPreferences
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.yakin.app.core.constants.NotificationConstants
import com.yakin.app.data.local.dao.ActivityDao
import com.yakin.app.data.local.entity.ActivityEntity
import com.yakin.app.data.local.entity.ActivityType
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import java.util.UUID

@HiltWorker
class InactivityWorker @AssistedInject constructor(
    @Assisted private val context: Context,
    @Assisted workerParams: WorkerParameters,
    private val activityDao: ActivityDao,
    private val prefs: SharedPreferences,
) : CoroutineWorker(context, workerParams) {

    override suspend fun doWork(): Result {
        val userId = prefs.getString("current_user_id", null) ?: return Result.success()
        val now = System.currentTimeMillis()
        val fourHoursAgo = now - 4 * 60 * 60 * 1_000L

        val recentActivity = activityDao.getActivityInRange(userId, fourHoursAgo, now)
        if (recentActivity.isNotEmpty()) return Result.success()

        activityDao.insert(
            ActivityEntity(
                id = UUID.randomUUID().toString(),
                userId = userId,
                type = ActivityType.INACTIVITY_ALERT,
                timestamp = now,
            )
        )

        val notification = NotificationCompat.Builder(context, NotificationConstants.CHANNEL_CAREGIVER_ALERTS)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle("Kontrol Hatırlatması")
            .setContentText("Son 4 saattir aktivite kaydedilmedi — iyimisiniz?")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .build()

        try {
            NotificationManagerCompat.from(context)
                .notify(NotificationConstants.NOTIFICATION_ID_INACTIVITY, notification)
        } catch (_: SecurityException) {}

        return Result.success()
    }
}
