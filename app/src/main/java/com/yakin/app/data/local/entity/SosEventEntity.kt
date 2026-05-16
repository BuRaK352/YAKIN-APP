package com.yakin.app.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.yakin.app.core.constants.DatabaseConstants

enum class SosStatus { ACTIVE, RESOLVED, CANCELLED }

@Entity(
    tableName = DatabaseConstants.TABLE_SOS_EVENTS,
    indices = [Index("userId"), Index("status"), Index("isSynced")]
)
data class SosEventEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val caregiverUserId: String? = null,
    val lat: Double,
    val lng: Double,
    val accuracy: Float = 0f,
    val timestamp: Long = System.currentTimeMillis(),
    val status: SosStatus = SosStatus.ACTIVE,
    val triggeredBy: String = "USER",
    val resolvedAt: Long? = null,
    val resolvedBy: String? = null,
    val notes: String? = null,
    // Sync fields
    val isSynced: Boolean = false,
    val updatedAt: Long = System.currentTimeMillis(),
    val syncRetryCount: Int = 0,
    val deviceId: String = "",
)
