package com.yakin.app.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.yakin.app.core.constants.DatabaseConstants

enum class ConsentType {
    LOCATION_TRACKING,
    FALL_DETECTION,
    MEDICATION_REMINDERS,
    CALL_SCREENING,
    CAREGIVER_PAIRING,
    DATA_SHARING,
    PUSH_NOTIFICATIONS,
}

@Entity(
    tableName = DatabaseConstants.TABLE_CONSENT_LOGS,
    indices = [Index("userId"), Index("type"), Index("isSynced")]
)
data class ConsentLogEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val type: ConsentType,
    val granted: Boolean,
    val timestamp: Long = System.currentTimeMillis(),
    val version: String = "1.0",
    val revokedAt: Long? = null,
    // Sync fields
    val isSynced: Boolean = false,
    val updatedAt: Long = System.currentTimeMillis(),
    val syncRetryCount: Int = 0,
    val deviceId: String = "",
)
