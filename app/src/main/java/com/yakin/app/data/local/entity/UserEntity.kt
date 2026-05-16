package com.yakin.app.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.yakin.app.core.constants.DatabaseConstants

enum class UserRole { CARE_RECIPIENT, CAREGIVER }

@Entity(
    tableName = DatabaseConstants.TABLE_USERS,
    indices = [Index("pairedUserId"), Index("isSynced")]
)
data class UserEntity(
    @PrimaryKey val userId: String,
    val role: UserRole,
    val displayName: String,
    val email: String,
    val pairedUserId: String? = null,
    val fcmToken: String? = null,
    val isActive: Boolean = true,
    val createdAt: Long = System.currentTimeMillis(),
    // Sync fields — required on every entity
    val isSynced: Boolean = false,
    val updatedAt: Long = System.currentTimeMillis(),
    val syncRetryCount: Int = 0,
    val deviceId: String = "",
)
