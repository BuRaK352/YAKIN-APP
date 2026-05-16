package com.yakin.app.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.yakin.app.core.constants.DatabaseConstants

@Entity(
    tableName = DatabaseConstants.TABLE_DEVICE_STATUS,
    indices = [Index("userId"), Index("isSynced")]
)
data class DeviceStatusEntity(
    @PrimaryKey val deviceId: String,
    val userId: String,
    val batteryLevel: Int = -1,
    val isCharging: Boolean = false,
    val isOnline: Boolean = true,
    val lastSeen: Long = System.currentTimeMillis(),
    val appVersionCode: Int = 0,
    val osVersion: String = "",
    val lastKnownLat: Double? = null,
    val lastKnownLng: Double? = null,
    // Sync fields
    val isSynced: Boolean = false,
    val updatedAt: Long = System.currentTimeMillis(),
    val syncRetryCount: Int = 0,
)
