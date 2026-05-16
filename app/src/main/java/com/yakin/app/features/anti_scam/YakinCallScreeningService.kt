package com.yakin.app.features.anti_scam

import android.content.SharedPreferences
import android.telecom.Call
import android.telecom.CallScreeningService
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.yakin.app.core.constants.NotificationConstants
import com.yakin.app.core.utils.TextToSpeechManager
import com.yakin.app.data.local.dao.ContactDao
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import javax.inject.Inject

@AndroidEntryPoint
class YakinCallScreeningService : CallScreeningService() {

    @Inject lateinit var contactDao: ContactDao
    @Inject lateinit var prefs: SharedPreferences
    @Inject lateinit var tts: TextToSpeechManager

    override fun onScreenCall(callDetails: Call.Details) {
        val number = callDetails.handle?.schemeSpecificPart
        val userId = prefs.getString("current_user_id", null)

        if (number == null || userId == null) {
            respondToCall(callDetails, CallResponse.Builder().build())
            return
        }

        val contact = runBlocking(Dispatchers.IO) { contactDao.getContactByPhone(number, userId) }

        if (contact != null && contact.isApproved) {
            respondToCall(callDetails, CallResponse.Builder().build())
        } else {
            postScamWarningNotification(number)
            tts.speak("Warning: Unknown caller. This person is not in your approved contacts.")
            respondToCall(callDetails, CallResponse.Builder().build())
        }
    }

    private fun postScamWarningNotification(number: String) {
        val notification = NotificationCompat.Builder(this, NotificationConstants.CHANNEL_CALL_BLOCKING)
            .setSmallIcon(android.R.drawable.ic_dialog_alert)
            .setContentTitle("Bilinmeyen Arayan")
            .setContentText("$number numarasından arama — onaylı kişilerinizde yok")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(false)
            .build()

        try {
            NotificationManagerCompat.from(this).notify(NOTIFICATION_ID_SCAM_WARNING, notification)
        } catch (_: SecurityException) {
            // POST_NOTIFICATIONS permission not granted
        }
    }

    companion object {
        private const val NOTIFICATION_ID_SCAM_WARNING = 4001
    }
}
