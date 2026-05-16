package com.yakin.app.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.yakin.app.core.constants.DatabaseConstants

enum class MedicationLogStatus { TAKEN, MISSED, SKIPPED, LATE }

@Entity(
    tableName = DatabaseConstants.TABLE_MEDICATION_LOGS,
    indices = [Index("medicationId"), Index("userId"), Index("scheduledAt"), Index("isSynced")]
)
data class MedicationLogEntity(
    @PrimaryKey val id: String,
    val medicationId: String,
    val userId: String,
    val caregiverUserId: String? = null,
    val scheduledAt: Long,
    val confirmedAt: Long? = null,
    val status: MedicationLogStatus,
    val confirmedBy: String? = null,
    // Sync fields
    val isSynced: Boolean = false,
    val updatedAt: Long = System.currentTimeMillis(),
    val syncRetryCount: Int = 0,
    val deviceId: String = "",
)
