package com.yakin.app.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.yakin.app.core.constants.DatabaseConstants

@Entity(
    tableName = DatabaseConstants.TABLE_MEDICATIONS,
    indices = [Index("userId"), Index("isActive"), Index("isSynced")]
)
data class MedicationEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val caregiverUserId: String? = null,
    val name: String,
    /** Schedule times as ISO time strings, e.g. ["08:00", "20:00"] */
    val scheduleTimes: List<String> = emptyList(),
    val dosageInstructions: String? = null,
    val photoUri: String? = null,
    val isActive: Boolean = true,
    val createdAt: Long = System.currentTimeMillis(),
    // Sync fields
    val isSynced: Boolean = false,
    val updatedAt: Long = System.currentTimeMillis(),
    val syncRetryCount: Int = 0,
    val deviceId: String = "",
)
