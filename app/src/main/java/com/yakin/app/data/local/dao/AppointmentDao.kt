package com.yakin.app.data.local.dao

import androidx.room.*
import com.yakin.app.data.local.entity.AppointmentEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface AppointmentDao {
    @Query("SELECT * FROM appointments WHERE userId = :userId AND appointmentDate >= :now ORDER BY appointmentDate ASC")
    fun observeUpcoming(userId: String, now: Long = System.currentTimeMillis()): Flow<List<AppointmentEntity>>

    @Query("SELECT * FROM appointments WHERE userId = :userId ORDER BY appointmentDate ASC")
    fun observeAll(userId: String): Flow<List<AppointmentEntity>>

    @Query("SELECT * FROM appointments WHERE id = :id")
    suspend fun getAppointment(id: String): AppointmentEntity?

    @Query("SELECT * FROM appointments WHERE isSynced = 0")
    suspend fun getUnsynced(): List<AppointmentEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(appointment: AppointmentEntity)

    @Query("DELETE FROM appointments WHERE id = :id")
    suspend fun delete(id: String)

    @Query("SELECT * FROM appointments WHERE userId = :userId AND appointmentDate >= :from AND appointmentDate <= :to AND reminderEnabled = 1")
    suspend fun getAppointmentsInRange(userId: String, from: Long, to: Long): List<AppointmentEntity>
}
