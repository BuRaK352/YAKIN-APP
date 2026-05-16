package com.yakin.app.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.yakin.app.core.constants.DatabaseConstants

@Entity(
    tableName = DatabaseConstants.TABLE_CONTACTS,
    indices = [Index("userId"), Index("isApproved"), Index("isEmergencyBypass"), Index("isSynced")]
)
data class ContactEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val caregiverUserId: String? = null,
    val name: String,
    val phoneNumber: String,
    val photoUri: String? = null,
    val isApproved: Boolean = false,
    val isEmergencyBypass: Boolean = false,
    val approvedBy: String? = null,
    val approvedAt: Long? = null,
    val displayOrder: Int = 0,
    // Sync fields
    val isSynced: Boolean = false,
    val updatedAt: Long = System.currentTimeMillis(),
    val syncRetryCount: Int = 0,
    val deviceId: String = "",
)
