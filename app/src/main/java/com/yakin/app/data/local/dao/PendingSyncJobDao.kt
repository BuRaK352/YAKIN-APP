package com.yakin.app.data.local.dao

import androidx.room.*
import com.yakin.app.data.local.entity.PendingSyncJobEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface PendingSyncJobDao {
    @Query("SELECT * FROM pending_sync_jobs ORDER BY scheduledAt ASC LIMIT :batchSize")
    suspend fun getNextBatch(batchSize: Int = 50): List<PendingSyncJobEntity>

    @Query("SELECT COUNT(*) FROM pending_sync_jobs")
    fun observePendingCount(): Flow<Int>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(job: PendingSyncJobEntity)

    @Query("UPDATE pending_sync_jobs SET retryCount = retryCount + 1, lastAttemptAt = :now WHERE id = :id")
    suspend fun incrementRetry(id: String, now: Long = System.currentTimeMillis())

    @Query("DELETE FROM pending_sync_jobs WHERE id = :id")
    suspend fun delete(id: String)

    @Query("DELETE FROM pending_sync_jobs WHERE retryCount >= :maxRetries")
    suspend fun pruneExhausted(maxRetries: Int = 5)

    @Query("DELETE FROM pending_sync_jobs")
    suspend fun deleteAll()
}
