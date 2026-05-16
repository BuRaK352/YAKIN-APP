package com.yakin.app.data.local.dao

import androidx.room.*
import com.yakin.app.data.local.entity.ConsentLogEntity
import com.yakin.app.data.local.entity.ConsentType
import kotlinx.coroutines.flow.Flow

@Dao
interface ConsentLogDao {
    @Query("SELECT * FROM consent_logs WHERE userId = :userId ORDER BY timestamp DESC")
    fun observeConsentLogs(userId: String): Flow<List<ConsentLogEntity>>

    @Query("SELECT * FROM consent_logs WHERE userId = :userId AND type = :type AND revokedAt IS NULL ORDER BY timestamp DESC LIMIT 1")
    suspend fun getActiveConsent(userId: String, type: ConsentType): ConsentLogEntity?

    @Query("SELECT * FROM consent_logs WHERE isSynced = 0")
    suspend fun getUnsyncedLogs(): List<ConsentLogEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(log: ConsentLogEntity)

    @Query("UPDATE consent_logs SET revokedAt = :revokedAt, isSynced = 0, updatedAt = :now WHERE id = :id")
    suspend fun revoke(id: String, revokedAt: Long, now: Long = System.currentTimeMillis())

    @Query("UPDATE consent_logs SET isSynced = 1, updatedAt = :timestamp WHERE id = :id")
    suspend fun markSynced(id: String, timestamp: Long = System.currentTimeMillis())

    @Query("DELETE FROM consent_logs WHERE userId = :userId")
    suspend fun deleteAll(userId: String)
}
