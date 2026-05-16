package com.yakin.app.features.medication

import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.yakin.app.core.constants.NotificationConstants
import com.yakin.app.core.utils.DateUtils
import com.yakin.app.core.utils.TextToSpeechManager
import com.yakin.app.data.local.dao.MedicationDao
import com.yakin.app.data.local.entity.MedicationEntity
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject

@HiltWorker
class MedicationReminderWorker @AssistedInject constructor(
    @Assisted private val context: Context,
    @Assisted workerParams: WorkerParameters,
    private val medicationDao: MedicationDao,
    private val prefs: SharedPreferences,
    private val tts: TextToSpeechManager,
) : CoroutineWorker(context, workerParams) {

    override suspend fun doWork(): Result {
        val userId = prefs.getString("current_user_id", null) ?: return Result.success()
        val medications = medicationDao.getActiveForUser(userId)
        if (medications.isEmpty()) return Result.success()

        val nowMs = System.currentTimeMillis()
        val windowMs = 15 * 60 * 1000L

        medications.forEach { medication ->
            medication.scheduleTimes.forEach { timeStr ->
                val scheduledMs = DateUtils.parseScheduleTimeToTodayMs(timeStr) ?: return@forEach
                if (scheduledMs in (nowMs - windowMs)..nowMs) {
                    postReminder(medication)
                    tts.speak("${medication.name} alma zamanı")
                }
            }
        }
        return Result.success()
    }

    private fun postReminder(medication: MedicationEntity) {
        val notificationId = NotificationConstants.NOTIFICATION_ID_MEDICATION_REMINDER +
                medication.id.hashCode().and(0xFFFF)
        val userId = prefs.getString("current_user_id", null) ?: return

        val markTakenIntent = Intent(context, MedicationActionReceiver::class.java).apply {
            action = MedicationActionReceiver.ACTION_MARK_TAKEN
            putExtra(MedicationActionReceiver.EXTRA_MEDICATION_ID, medication.id)
            putExtra(MedicationActionReceiver.EXTRA_MEDICATION_NAME, medication.name)
            putExtra(MedicationActionReceiver.EXTRA_NOTIFICATION_ID, notificationId)
        }
        val markTakenPi = PendingIntent.getBroadcast(
            context,
            notificationId,
            markTakenIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        val notification = NotificationCompat.Builder(context, NotificationConstants.CHANNEL_MEDICATION)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle("${medication.name} zamanı")
            .setContentText(
                medication.dosageInstructions?.ifBlank { "İlacınızı şimdi alın" }
                    ?: "İlacınızı şimdi alın"
            )
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .addAction(
                android.R.drawable.ic_input_add,
                "Aldım",
                markTakenPi,
            )
            .build()

        try {
            NotificationManagerCompat.from(context).notify(notificationId, notification)
        } catch (_: SecurityException) {
            // POST_NOTIFICATIONS permission not granted
        }
    }
}
