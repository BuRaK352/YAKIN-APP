package com.yakin.app.features.tracking

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.google.android.gms.location.Geofence
import com.google.android.gms.location.GeofencingEvent
import com.yakin.app.core.constants.NotificationConstants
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
class GeofenceBroadcastReceiver : BroadcastReceiver() {

    @Inject lateinit var activityDao: ActivityDao
    @Inject lateinit var prefs: SharedPreferences
    @Inject @Named("deviceId") lateinit var deviceId: String

    override fun onReceive(context: Context, intent: Intent) {
        @Suppress("DEPRECATION")
        val event = GeofencingEvent.fromIntent(intent) ?: return
        if (event.hasError()) return

        val type = when (event.geofenceTransition) {
            Geofence.GEOFENCE_TRANSITION_EXIT -> ActivityType.GEOFENCE_EXITED
            Geofence.GEOFENCE_TRANSITION_ENTER -> ActivityType.GEOFENCE_ENTERED
            else -> return
        }

        val userId = prefs.getString("current_user_id", null) ?: return
        val pendingResult = goAsync()

        CoroutineScope(Dispatchers.IO).launch {
            try {
                activityDao.insert(
                    ActivityEntity(
                        id = UUID.randomUUID().toString(),
                        userId = userId,
                        type = type,
                        timestamp = System.currentTimeMillis(),
                        deviceId = deviceId,
                    )
                )
                postGeofenceNotification(context, type)
            } finally {
                pendingResult.finish()
            }
        }
    }

    private fun postGeofenceNotification(context: Context, type: ActivityType) {
        val (title, text, notifId) = when (type) {
            ActivityType.GEOFENCE_EXITED -> Triple(
                "Safe Zone Alert",
                "Your care recipient has left their safe zone",
                NotificationConstants.NOTIFICATION_ID_GEOFENCE_EXIT,
            )
            else -> Triple(
                "Safe Zone Update",
                "Your care recipient has returned home",
                NotificationConstants.NOTIFICATION_ID_GEOFENCE_EXIT + 1,
            )
        }

        val notification = NotificationCompat.Builder(context, NotificationConstants.CHANNEL_CAREGIVER_ALERTS)
            .setSmallIcon(android.R.drawable.ic_dialog_alert)
            .setContentTitle(title)
            .setContentText(text)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .build()

        try {
            NotificationManagerCompat.from(context).notify(notifId, notification)
        } catch (_: SecurityException) {}
    }
}
