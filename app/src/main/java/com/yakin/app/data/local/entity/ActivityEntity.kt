package com.yakin.app.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.yakin.app.core.constants.DatabaseConstants

enum class ActivityType {
    SOS_TRIGGERED,
    SOS_RESOLVED,
    SOS_CANCELLED,
    MEDICATION_TAKEN,
    MEDICATION_MISSED,
    MEDICATION_SKIPPED,
    GEOFENCE_ENTERED,
    GEOFENCE_EXITED,
    CALL_RECEIVED,
    CALL_BLOCKED,
    CHECK_IN_COMPLETED,
    APP_OPENED,
    CAREGIVER_PAIRED,
    CONSENT_GRANTED,
    CONSENT_REVOKED,
    DEVICE_BOOT,
    FALL_DETECTED,
    FALL_DISMISSED,
    INACTIVITY_ALERT,
}

@Entity(
    tableName = DatabaseConstants.TABLE_ACTIVITY,
    indices = [Index("userId"), Index("type"), Index("timestamp"), Index("isSynced")]
)
data class ActivityEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val caregiverUserId: String? = null,
    val type: ActivityType,
    val timestamp: Long = System.currentTimeMillis(),
    /** JSON string for arbitrary event-specific data */
    val metadata: String = "{}",
    // Sync fields
    val isSynced: Boolean = false,
    val updatedAt: Long = System.currentTimeMillis(),
    val syncRetryCount: Int = 0,
    val deviceId: String = "",
)
