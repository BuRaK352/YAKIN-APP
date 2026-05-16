package com.yakin.app.features.appointments

import android.content.Context
import android.content.SharedPreferences
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.yakin.app.R
import com.yakin.app.core.constants.NotificationConstants
import com.yakin.app.data.local.dao.AppointmentDao
import com.yakin.app.data.local.entity.AppointmentEntity
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@HiltWorker
class AppointmentReminderWorker @AssistedInject constructor(
    @Assisted private val context: Context,
    @Assisted workerParams: WorkerParameters,
    private val appointmentDao: AppointmentDao,
    private val prefs: SharedPreferences,
) : CoroutineWorker(context, workerParams) {

    override suspend fun doWork(): Result {
        val userId = prefs.getString("current_user_id", null) ?: return Result.success()
        val now = System.currentTimeMillis()
        val in24h = now + 24 * 60 * 60 * 1000L

        val upcoming = appointmentDao.getAppointmentsInRange(userId, now, in24h)
        upcoming.forEach { postReminder(it) }

        return Result.success()
    }

    private fun postReminder(appointment: AppointmentEntity) {
        val dateFormat = SimpleDateFormat("dd MMM HH:mm", Locale.getDefault())
        val timeStr = dateFormat.format(Date(appointment.appointmentDate))

        val notification = NotificationCompat.Builder(context, NotificationConstants.CHANNEL_GENERAL)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle("Yaklaşan Randevu")
            .setContentText("${appointment.doctorName} — $timeStr")
            .setStyle(NotificationCompat.BigTextStyle()
                .bigText("${appointment.doctorName}${if (appointment.clinicName.isNotBlank()) " • ${appointment.clinicName}" else ""} — $timeStr"))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .build()

        val notificationId = NotificationConstants.NOTIFICATION_ID_APPOINTMENT +
                appointment.id.hashCode().and(0xFFFF)
        NotificationManagerCompat.from(context).notify(notificationId, notification)
    }
}
