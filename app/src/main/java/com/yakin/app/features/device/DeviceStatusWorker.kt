package com.yakin.app.features.device

import android.content.Context
import android.content.SharedPreferences
import android.os.Build
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import com.yakin.app.core.utils.BatteryUtils
import com.yakin.app.core.utils.DeviceUtils
import com.yakin.app.core.utils.NetworkUtils
import com.yakin.app.data.local.dao.DeviceStatusDao
import com.yakin.app.data.local.entity.DeviceStatusEntity
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import kotlinx.coroutines.tasks.await
import javax.inject.Named

@HiltWorker
class DeviceStatusWorker @AssistedInject constructor(
    @Assisted private val context: Context,
    @Assisted workerParams: WorkerParameters,
    private val deviceStatusDao: DeviceStatusDao,
    private val firestore: FirebaseFirestore,
    private val prefs: SharedPreferences,
    @Named("deviceId") private val deviceId: String,
) : CoroutineWorker(context, workerParams) {

    override suspend fun doWork(): Result {
        val userId = prefs.getString("current_user_id", null) ?: return Result.success()

        val now = System.currentTimeMillis()
        val entity = DeviceStatusEntity(
            deviceId = deviceId,
            userId = userId,
            batteryLevel = BatteryUtils.getBatteryLevel(context),
            isCharging = BatteryUtils.isCharging(context),
            isOnline = NetworkUtils.isConnected(context),
            lastSeen = now,
            appVersionCode = DeviceUtils.getAppVersionCode(context),
            osVersion = Build.VERSION.RELEASE,
            isSynced = false,
            updatedAt = now,
        )
        deviceStatusDao.upsert(entity)

        // Sync to Firestore for real-time caregiver dashboard visibility
        try {
            firestore.collection("device_status").document(deviceId).set(
                mapOf(
                    "deviceId" to deviceId,
                    "userId" to userId,
                    "batteryLevel" to entity.batteryLevel,
                    "isCharging" to entity.isCharging,
                    "isOnline" to entity.isOnline,
                    "lastSeen" to now,
                    "appVersionCode" to entity.appVersionCode,
                    "osVersion" to entity.osVersion,
                    "lastKnownLat" to entity.lastKnownLat,
                    "lastKnownLng" to entity.lastKnownLng,
                    "updatedAt" to now,
                ),
                SetOptions.merge(),
            ).await()
            deviceStatusDao.upsert(entity.copy(isSynced = true))
        } catch (_: Exception) {
            // Firestore sync failure is non-fatal; Room data is the source of truth offline
        }

        return Result.success()
    }
}
