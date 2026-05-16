package com.yakin.app.features.fall_detection

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import androidx.core.app.NotificationManagerCompat
import com.yakin.app.data.local.dao.ActivityDao
import com.yakin.app.data.local.entity.ActivityEntity
import com.yakin.app.data.local.entity.ActivityType
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject
import javax.inject.Named

@AndroidEntryPoint
class FallDismissReceiver : BroadcastReceiver() {

    @Inject lateinit var activityDao: ActivityDao
    @Inject lateinit var prefs: SharedPreferences
    @Inject @Named("deviceId") lateinit var deviceId: String

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != ACTION_FALL_DISMISS) return
        val userId = prefs.getString("current_user_id", null) ?: return
        val notificationId = intent.getIntExtra(EXTRA_NOTIFICATION_ID, -1)

        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                activityDao.insert(
                    ActivityEntity(
                        id = UUID.randomUUID().toString(),
                        userId = userId,
                        type = ActivityType.FALL_DISMISSED,
                        timestamp = System.currentTimeMillis(),
                        metadata = "{}",
                        deviceId = deviceId,
                    )
                )
                if (notificationId != -1) {
                    NotificationManagerCompat.from(context).cancel(notificationId)
                }
            } finally {
                pendingResult.finish()
            }
        }
    }

    companion object {
        const val ACTION_FALL_DISMISS = "com.yakin.app.ACTION_FALL_DISMISS"
        const val EXTRA_NOTIFICATION_ID = "notification_id"
    }
}
