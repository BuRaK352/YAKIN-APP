package com.yakin.app.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import java.util.UUID

@Entity(
    tableName = "appointments",
    indices = [Index("userId"), Index("appointmentDate")],
)
data class AppointmentEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val userId: String,
    val doctorName: String,
    val clinicName: String = "",
    val appointmentDate: Long,
    val notes: String = "",
    val reminderEnabled: Boolean = true,
    val isSynced: Boolean = false,
    val updatedAt: Long = System.currentTimeMillis(),
    val deviceId: String = "",
)
