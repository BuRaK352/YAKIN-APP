package com.yakin.app.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.yakin.app.core.constants.DatabaseConstants

enum class CallDirection { INCOMING, OUTGOING, MISSED }

@Entity(
    tableName = DatabaseConstants.TABLE_CALL_LOGS,
    indices = [Index("userId"), Index("timestamp"), Index("wasBlocked"), Index("isSynced")]
)
data class CallLogEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val caregiverUserId: String? = null,
    val phoneNumber: String,
    val timestamp: Long = System.currentTimeMillis(),
    val direction: CallDirection,
    val wasBlocked: Boolean = false,
    val wasScamWarned: Boolean = false,
    val durationSeconds: Int = 0,
    val caregiverAlerted: Boolean = false,
    // Sync fields
    val isSynced: Boolean = false,
    val updatedAt: Long = System.currentTimeMillis(),
    val syncRetryCount: Int = 0,
    val deviceId: String = "",
)
