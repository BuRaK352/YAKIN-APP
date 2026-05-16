package com.yakin.app.features.fall_detection

import android.app.Notification
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.IBinder
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.yakin.app.core.constants.NotificationConstants
import com.yakin.app.core.utils.TextToSpeechManager
import com.yakin.app.data.local.dao.ActivityDao
import com.yakin.app.data.local.dao.DeviceStatusDao
import com.yakin.app.data.local.dao.SosEventDao
import com.yakin.app.data.local.entity.ActivityEntity
import com.yakin.app.data.local.entity.ActivityType
import com.yakin.app.data.local.entity.SosEventEntity
import com.yakin.app.data.local.entity.SosStatus
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject
import javax.inject.Named
import kotlin.math.sqrt

@AndroidEntryPoint
class FallDetectionService : Service(), SensorEventListener {

    @Inject lateinit var activityDao: ActivityDao
    @Inject lateinit var sosEventDao: SosEventDao
    @Inject lateinit var deviceStatusDao: DeviceStatusDao
    @Inject lateinit var prefs: SharedPreferences
    @Inject @Named("deviceId") lateinit var deviceId: String
    @Inject lateinit var tts: TextToSpeechManager

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private lateinit var sensorManager: SensorManager
    private var confirmationJob: Job? = null

    private enum class FallState { IDLE, FREEFALL, CONFIRMING }
    private var fallState = FallState.IDLE
    private var freefallStartMs = 0L

    override fun onCreate() {
        super.onCreate()
        sensorManager = getSystemService(SENSOR_SERVICE) as SensorManager
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_DISMISS_FALL) {
            onFallDismissed()
            return START_STICKY
        }
        startForeground(NotificationConstants.NOTIFICATION_ID_FALL_DETECTION, buildIdleNotification())
        val accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        accelerometer?.let { sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_GAME) }
        return START_STICKY
    }

    override fun onSensorChanged(event: SensorEvent) {
        val x = event.values[0]
        val y = event.values[1]
        val z = event.values[2]
        val magnitude = sqrt(x * x + y * y + z * z)
        val nowMs = System.currentTimeMillis()

        when (fallState) {
            FallState.IDLE -> {
                if (magnitude < THRESHOLD_FREEFALL) {
                    fallState = FallState.FREEFALL
                    freefallStartMs = nowMs
                }
            }
            FallState.FREEFALL -> {
                val elapsed = nowMs - freefallStartMs
                when {
                    magnitude > THRESHOLD_IMPACT && elapsed >= FREEFALL_MIN_MS -> {
                        fallState = FallState.CONFIRMING
                        onFallCandidate()
                    }
                    elapsed > FREEFALL_MAX_MS -> fallState = FallState.IDLE
                }
            }
            FallState.CONFIRMING -> Unit
        }
    }

    private fun onFallCandidate() {
        tts.speak("Düşme algılandı. İyi misiniz? İyiyseniz bildirime dokunun.")
        postFallAlertNotification()
        confirmationJob = serviceScope.launch {
            delay(CONFIRM_WINDOW_MS)
            confirmFall()
        }
    }

    private suspend fun confirmFall() {
        val uid = prefs.getString("current_user_id", null) ?: run {
            fallState = FallState.IDLE
            return
        }
        val deviceStatus = deviceStatusDao.observeForUser(uid).first()
        val now = System.currentTimeMillis()
        val eventId = UUID.randomUUID().toString()

        activityDao.insert(
            ActivityEntity(
                id = UUID.randomUUID().toString(),
                userId = uid,
                type = ActivityType.FALL_DETECTED,
                timestamp = now,
                deviceId = deviceId,
            )
        )
        sosEventDao.upsert(
            SosEventEntity(
                id = eventId,
                userId = uid,
                lat = deviceStatus?.lastKnownLat ?: 0.0,
                lng = deviceStatus?.lastKnownLng ?: 0.0,
                timestamp = now,
                status = SosStatus.ACTIVE,
                triggeredBy = "FALL_DETECTION",
                deviceId = deviceId,
            )
        )
        fallState = FallState.IDLE
        try {
            NotificationManagerCompat.from(this@FallDetectionService)
                .notify(NotificationConstants.NOTIFICATION_ID_FALL_DETECTION, buildIdleNotification())
        } catch (_: SecurityException) {}
    }

    private fun onFallDismissed() {
        confirmationJob?.cancel()
        confirmationJob = null
        serviceScope.launch {
            val uid = prefs.getString("current_user_id", null) ?: return@launch
            activityDao.insert(
                ActivityEntity(
                    id = UUID.randomUUID().toString(),
                    userId = uid,
                    type = ActivityType.FALL_DISMISSED,
                    timestamp = System.currentTimeMillis(),
                    deviceId = deviceId,
                )
            )
        }
        fallState = FallState.IDLE
        try {
            NotificationManagerCompat.from(this)
                .notify(NotificationConstants.NOTIFICATION_ID_FALL_DETECTION, buildIdleNotification())
        } catch (_: SecurityException) {}
    }

    private fun buildMainActivityIntent(): PendingIntent {
        val intent = Intent(this, com.yakin.app.MainActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP)
        }
        return PendingIntent.getActivity(
            this, 0, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
    }

    private fun buildIdleNotification(): Notification =
        NotificationCompat.Builder(this, NotificationConstants.CHANNEL_GENERAL)
            .setContentTitle("Düşme Algılama Aktif")
            .setContentText("Arka planda düşme izleniyor")
            .setSmallIcon(android.R.drawable.ic_menu_compass)
            .setContentIntent(buildMainActivityIntent())
            .setOngoing(true)
            .setSilent(true)
            .build()

    private fun postFallAlertNotification() {
        val dismissIntent = Intent(this, FallDetectionService::class.java).apply {
            action = ACTION_DISMISS_FALL
        }
        val dismissPi = PendingIntent.getService(
            this,
            DISMISS_REQUEST_CODE,
            dismissIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        val notification = NotificationCompat.Builder(this, NotificationConstants.CHANNEL_SOS)
            .setSmallIcon(android.R.drawable.ic_dialog_alert)
            .setContentTitle("Düşme Algılandı!")
            .setContentText("İyi misiniz? 30 saniye içinde bakıcınıza uyarı gönderilecek.")
            .setPriority(NotificationCompat.PRIORITY_MAX)
            .setContentIntent(buildMainActivityIntent())
            .setOngoing(true)
            .setAutoCancel(false)
            .addAction(0, "İyiyim", dismissPi)
            .build()
        try {
            NotificationManagerCompat.from(this)
                .notify(NotificationConstants.NOTIFICATION_ID_FALL_DETECTION, notification)
        } catch (_: SecurityException) {}
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onDestroy() {
        sensorManager.unregisterListener(this)
        serviceScope.cancel()
        super.onDestroy()
    }

    companion object {
        const val ACTION_DISMISS_FALL = "com.yakin.app.ACTION_FALL_DISMISS"
        private const val DISMISS_REQUEST_CODE = 9001

        private const val THRESHOLD_FREEFALL = 3.0f   // m/s² — near-weightless (free fall ~0)
        private const val THRESHOLD_IMPACT = 25.0f    // m/s² — ~2.5g impact spike

        private const val FREEFALL_MIN_MS = 80L
        private const val FREEFALL_MAX_MS = 600L
        private const val CONFIRM_WINDOW_MS = 30_000L
    }
}
