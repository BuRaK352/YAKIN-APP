package com.yakin.app.data.local.dao

import androidx.room.*
import com.yakin.app.data.local.entity.CallLogEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CallLogDao {
    @Query("SELECT * FROM call_logs WHERE userId = :userId ORDER BY timestamp DESC")
    fun observeCallLogs(userId: String): Flow<List<CallLogEntity>>

    @Query("SELECT * FROM call_logs WHERE userId = :userId AND wasBlocked = 1 ORDER BY timestamp DESC LIMIT :limit")
    fun observeBlockedCalls(userId: String, limit: Int = 50): Flow<List<CallLogEntity>>

    @Query("SELECT * FROM call_logs WHERE isSynced = 0")
    suspend fun getUnsyncedLogs(): List<CallLogEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(log: CallLogEntity)

    @Query("UPDATE call_logs SET isSynced = 1, updatedAt = :timestamp WHERE id = :id")
    suspend fun markSynced(id: String, timestamp: Long = System.currentTimeMillis())

    @Query("DELETE FROM call_logs WHERE userId = :userId AND timestamp < :before")
    suspend fun deleteOlderThan(userId: String, before: Long)

    @Query("DELETE FROM call_logs WHERE userId = :userId")
    suspend fun deleteAll(userId: String)
}
