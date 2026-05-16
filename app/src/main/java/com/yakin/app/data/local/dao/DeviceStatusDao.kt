package com.yakin.app.data.local.dao

import androidx.room.*
import com.yakin.app.data.local.entity.DeviceStatusEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface DeviceStatusDao {
    @Query("SELECT * FROM device_status WHERE deviceId = :deviceId")
    fun observeDeviceStatus(deviceId: String): Flow<DeviceStatusEntity?>

    @Query("SELECT * FROM device_status WHERE userId = :userId")
    fun observeDevicesForUser(userId: String): Flow<List<DeviceStatusEntity>>

    @Query("SELECT * FROM device_status WHERE userId = :userId LIMIT 1")
    fun observeForUser(userId: String): Flow<DeviceStatusEntity?>

    @Query("SELECT * FROM device_status WHERE isSynced = 0")
    suspend fun getUnsyncedStatus(): List<DeviceStatusEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(status: DeviceStatusEntity)

    @Query("UPDATE device_status SET batteryLevel = :battery, isCharging = :charging, isOnline = :online, lastSeen = :now, isSynced = 0, updatedAt = :now WHERE deviceId = :deviceId")
    suspend fun updateHeartbeat(deviceId: String, battery: Int, charging: Boolean, online: Boolean, now: Long = System.currentTimeMillis())

    @Query("UPDATE device_status SET isSynced = 1, updatedAt = :timestamp WHERE deviceId = :deviceId")
    suspend fun markSynced(deviceId: String, timestamp: Long = System.currentTimeMillis())

    @Query("UPDATE device_status SET lastKnownLat = :lat, lastKnownLng = :lng, lastSeen = :now, isOnline = 1, updatedAt = :now WHERE deviceId = :deviceId")
    suspend fun updateLocation(deviceId: String, lat: Double, lng: Double, now: Long = System.currentTimeMillis())

    @Query("DELETE FROM device_status WHERE deviceId = :deviceId")
    suspend fun delete(deviceId: String)
}
