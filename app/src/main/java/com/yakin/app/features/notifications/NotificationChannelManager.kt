package com.yakin.app.features.notifications

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import androidx.core.app.NotificationManagerCompat
import com.yakin.app.core.constants.NotificationConstants
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class NotificationChannelManager @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    fun createAllChannels() {
        val manager = NotificationManagerCompat.from(context)
        manager.createNotificationChannels(
            listOf(
                NotificationChannel(
                    NotificationConstants.CHANNEL_SOS,
                    "SOS Alerts",
                    NotificationManager.IMPORTANCE_HIGH,
                ).apply {
                    description = "Critical SOS emergency alerts"
                    enableVibration(true)
                    enableLights(true)
                    // SOS overrides Do Not Disturb and shows on lock screen
                    setBypassDnd(true)
                    lockscreenVisibility = Notification.VISIBILITY_PUBLIC
                },
                NotificationChannel(
                    NotificationConstants.CHANNEL_MEDICATION,
                    "Medication Reminders",
                    NotificationManager.IMPORTANCE_HIGH,
                ).apply {
                    description = "Scheduled medication reminders and missed dose alerts"
                    enableVibration(true)
                },
                NotificationChannel(
                    NotificationConstants.CHANNEL_CAREGIVER_ALERTS,
                    "Caregiver Alerts",
                    NotificationManager.IMPORTANCE_DEFAULT,
                ).apply {
                    description = "Alerts sent to caregivers about care recipient status"
                },
                NotificationChannel(
                    NotificationConstants.CHANNEL_CALL_BLOCKING,
                    "Call Blocking",
                    NotificationManager.IMPORTANCE_LOW,
                ).apply {
                    description = "Notifications when an incoming call is blocked"
                },
                NotificationChannel(
                    NotificationConstants.CHANNEL_LOCATION,
                    "Location Service",
                    NotificationManager.IMPORTANCE_LOW,
                ).apply {
                    description = "Background location tracking service"
                    setShowBadge(false)
                },
                NotificationChannel(
                    NotificationConstants.CHANNEL_GENERAL,
                    "General",
                    NotificationManager.IMPORTANCE_DEFAULT,
                ).apply {
                    description = "General app notifications and updates"
                },
            )
        )
    }
}
