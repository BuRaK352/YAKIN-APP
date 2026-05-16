package com.yakin.app.features.notifications

import android.app.NotificationManager
import androidx.core.app.NotificationCompat
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import com.yakin.app.R
import com.yakin.app.core.constants.NotificationConstants
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class YakinMessagingService : FirebaseMessagingService() {

    @Inject lateinit var auth: FirebaseAuth
    @Inject lateinit var firestore: FirebaseFirestore

    override fun onNewToken(token: String) {
        val uid = auth.currentUser?.uid ?: return
        firestore.collection("users").document(uid)
            .update("fcmToken", token)
    }

    override fun onMessageReceived(message: RemoteMessage) {
        val type = message.data[NotificationConstants.FCM_KEY_TYPE] ?: return
        when (type) {
            NotificationConstants.PUSH_TYPE_SOS -> postSosNotification(message)
            NotificationConstants.PUSH_TYPE_MEDICATION_REMINDER -> postMedicationNotification(message)
            NotificationConstants.PUSH_TYPE_MEDICATION_MISSED -> postMedicationMissedNotification(message)
            NotificationConstants.PUSH_TYPE_FALL_DETECTED -> postFallNotification(message)
            NotificationConstants.PUSH_TYPE_GEOFENCE_EXIT -> postGeofenceExitNotification(message)
            NotificationConstants.PUSH_TYPE_LOW_BATTERY -> postLowBatteryNotification(message)
            NotificationConstants.PUSH_TYPE_INACTIVITY -> postInactivityNotification(message)
            NotificationConstants.PUSH_TYPE_DEVICE_OFFLINE -> postDeviceOfflineNotification(message)
        }
    }

    private fun postSosNotification(message: RemoteMessage) {
        val title = message.notification?.title ?: "SOS Alert"
        val body = message.notification?.body ?: "Your care recipient has triggered an SOS"
        notify(NotificationConstants.NOTIFICATION_ID_SOS_ACTIVE, NotificationConstants.CHANNEL_SOS, title, body, highPriority = true)
    }

    private fun postMedicationNotification(message: RemoteMessage) {
        val title = message.notification?.title ?: "Medication Reminder"
        val body = message.notification?.body ?: "Time to take your medication"
        notify(NotificationConstants.NOTIFICATION_ID_MEDICATION_REMINDER, NotificationConstants.CHANNEL_MEDICATION, title, body)
    }

    private fun postMedicationMissedNotification(message: RemoteMessage) {
        val title = message.notification?.title ?: "Missed Medication"
        val body = message.notification?.body ?: "Your care recipient missed their medication"
        notify(NotificationConstants.NOTIFICATION_ID_MEDICATION_MISSED, NotificationConstants.CHANNEL_CAREGIVER_ALERTS, title, body, highPriority = true)
    }

    private fun postFallNotification(message: RemoteMessage) {
        val title = message.notification?.title ?: "Fall Detected"
        val body = message.notification?.body ?: "A possible fall has been detected"
        notify(NotificationConstants.NOTIFICATION_ID_SOS_ACTIVE + 100, NotificationConstants.CHANNEL_SOS, title, body, highPriority = true)
    }

    private fun postGeofenceExitNotification(message: RemoteMessage) {
        val title = message.notification?.title ?: "Safe Zone Alert"
        val body = message.notification?.body ?: "Your care recipient has left their safe zone"
        notify(NotificationConstants.NOTIFICATION_ID_GEOFENCE_EXIT, NotificationConstants.CHANNEL_CAREGIVER_ALERTS, title, body, highPriority = true)
    }

    private fun postLowBatteryNotification(message: RemoteMessage) {
        val title = message.notification?.title ?: "Low Battery"
        val body = message.notification?.body ?: "Your care recipient's device battery is low"
        notify(NotificationConstants.NOTIFICATION_ID_LOW_BATTERY, NotificationConstants.CHANNEL_CAREGIVER_ALERTS, title, body)
    }

    private fun postInactivityNotification(message: RemoteMessage) {
        val title = message.notification?.title ?: "Check In Reminder"
        val body = message.notification?.body ?: "No activity recorded in the last 4 hours"
        notify(NotificationConstants.NOTIFICATION_ID_INACTIVITY, NotificationConstants.CHANNEL_CAREGIVER_ALERTS, title, body, highPriority = true)
    }

    private fun postDeviceOfflineNotification(message: RemoteMessage) {
        val title = message.notification?.title ?: "Device Offline"
        val body = message.notification?.body ?: "Your care recipient's device appears to be offline"
        notify(NotificationConstants.NOTIFICATION_ID_DEVICE_OFFLINE, NotificationConstants.CHANNEL_CAREGIVER_ALERTS, title, body)
    }

    private fun notify(id: Int, channelId: String, title: String, body: String, highPriority: Boolean = false) {
        val priority = if (highPriority) NotificationCompat.PRIORITY_HIGH else NotificationCompat.PRIORITY_DEFAULT
        val notification = NotificationCompat.Builder(this, channelId)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(title)
            .setContentText(body)
            .setPriority(priority)
            .setAutoCancel(true)
            .build()
        val nm = getSystemService(NOTIFICATION_SERVICE) as NotificationManager
        nm.notify(id, notification)
    }
}
