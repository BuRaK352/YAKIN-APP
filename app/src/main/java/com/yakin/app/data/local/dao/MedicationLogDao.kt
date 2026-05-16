package com.yakin.app.data.local.dao

import androidx.room.*
import com.yakin.app.data.local.entity.MedicationLogEntity
import com.yakin.app.data.local.entity.MedicationLogStatus
import kotlinx.coroutines.flow.Flow

@Dao
interface MedicationLogDao {
    @Query("SELECT * FROM medication_logs WHERE userId = :userId ORDER BY scheduledAt DESC")
    fun observeLogs(userId: String): Flow<List<MedicationLogEntity>>

    @Query("SELECT * FROM medication_logs WHERE medicationId = :medicationId ORDER BY scheduledAt DESC LIMIT :limit")
    fun observeLogsForMedication(medicationId: String, limit: Int = 30): Flow<List<MedicationLogEntity>>

    @Query("SELECT * FROM medication_logs WHERE userId = :userId AND scheduledAt BETWEEN :from AND :to ORDER BY scheduledAt DESC")
    suspend fun getLogsInRange(userId: String, from: Long, to: Long): List<MedicationLogEntity>

    @Query("SELECT * FROM medication_logs WHERE userId = :userId AND scheduledAt BETWEEN :from AND :to ORDER BY scheduledAt DESC")
    fun observeForDateRange(userId: String, from: Long, to: Long): Flow<List<MedicationLogEntity>>

    @Query("SELECT * FROM medication_logs WHERE isSynced = 0")
    suspend fun getUnsyncedLogs(): List<MedicationLogEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(log: MedicationLogEntity)

    @Update
    suspend fun update(log: MedicationLogEntity)

    @Query("UPDATE medication_logs SET status = :status, confirmedAt = :confirmedAt, isSynced = 0, updatedAt = :now WHERE id = :id")
    suspend fun confirm(id: String, status: MedicationLogStatus, confirmedAt: Long, now: Long = System.currentTimeMillis())

    @Query("UPDATE medication_logs SET isSynced = 1, updatedAt = :timestamp WHERE id = :id")
    suspend fun markSynced(id: String, timestamp: Long = System.currentTimeMillis())

    @Query("DELETE FROM medication_logs WHERE userId = :userId")
    suspend fun deleteAll(userId: String)
}
