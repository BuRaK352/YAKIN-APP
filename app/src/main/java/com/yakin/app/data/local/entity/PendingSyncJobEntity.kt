package com.yakin.app.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.yakin.app.core.constants.DatabaseConstants

enum class SyncOperation { CREATE, UPDATE, DELETE }

@Entity(
    tableName = DatabaseConstants.TABLE_PENDING_SYNC_JOBS,
    indices = [Index("entityType"), Index("retryCount"), Index("scheduledAt")]
)
data class PendingSyncJobEntity(
    @PrimaryKey val id: String,
    val entityType: String,
    val entityId: String,
    val operation: SyncOperation,
    val retryCount: Int = 0,
    val scheduledAt: Long = System.currentTimeMillis(),
    val lastAttemptAt: Long? = null,
    // Sync fields (the sync job itself doesn't need full sync fields, but keep consistent)
    val isSynced: Boolean = false,
    val updatedAt: Long = System.currentTimeMillis(),
    val syncRetryCount: Int = 0,
    val deviceId: String = "",
)
