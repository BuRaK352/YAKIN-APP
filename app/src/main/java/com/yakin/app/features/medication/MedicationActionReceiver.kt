package com.yakin.app.features.medication

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import androidx.core.app.NotificationManagerCompat
import com.yakin.app.core.constants.NotificationConstants
import com.yakin.app.data.local.dao.ActivityDao
import com.yakin.app.data.local.dao.MedicationLogDao
import com.yakin.app.data.local.entity.ActivityEntity
import com.yakin.app.data.local.entity.ActivityType
import com.yakin.app.data.local.entity.MedicationLogEntity
import com.yakin.app.data.local.entity.MedicationLogStatus
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject
import javax.inject.Named

@AndroidEntryPoint
class MedicationActionReceiver : BroadcastReceiver() {

    @Inject lateinit var medicationLogDao: MedicationLogDao
    @Inject lateinit var activityDao: ActivityDao
    @Inject lateinit var prefs: SharedPreferences
    @Inject @Named("deviceId") lateinit var deviceId: String

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != ACTION_MARK_TAKEN) return
        val medicationId = intent.getStringExtra(EXTRA_MEDICATION_ID) ?: return
        val medicationName = intent.getStringExtra(EXTRA_MEDICATION_NAME) ?: ""
        val notificationId = intent.getIntExtra(EXTRA_NOTIFICATION_ID, -1)
        val userId = prefs.getString("current_user_id", null) ?: return

        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val now = System.currentTimeMillis()
                medicationLogDao.upsert(
                    MedicationLogEntity(
                        id = UUID.randomUUID().toString(),
                        medicationId = medicationId,
                        userId = userId,
                        scheduledAt = now,
                        confirmedAt = now,
                        status = MedicationLogStatus.TAKEN,
                        confirmedBy = userId,
                        deviceId = deviceId,
                    )
                )
                activityDao.insert(
                    ActivityEntity(
                        id = UUID.randomUUID().toString(),
                        userId = userId,
                        type = ActivityType.MEDICATION_TAKEN,
                        timestamp = now,
                        metadata = """{"medicationId":"$medicationId","name":"$medicationName","source":"notification"}""",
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
        const val ACTION_MARK_TAKEN = "com.yakin.app.ACTION_MEDICATION_MARK_TAKEN"
        const val EXTRA_MEDICATION_ID = "medication_id"
        const val EXTRA_MEDICATION_NAME = "medication_name"
        const val EXTRA_NOTIFICATION_ID = "notification_id"
    }
}
