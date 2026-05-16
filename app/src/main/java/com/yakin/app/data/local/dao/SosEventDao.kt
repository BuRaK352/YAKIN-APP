package com.yakin.app.data.local.dao

import androidx.room.*
import com.yakin.app.data.local.entity.SosEventEntity
import com.yakin.app.data.local.entity.SosStatus
import kotlinx.coroutines.flow.Flow

@Dao
interface SosEventDao {
    @Query("SELECT * FROM sos_events WHERE userId = :userId ORDER BY timestamp DESC")
    fun observeSosEvents(userId: String): Flow<List<SosEventEntity>>

    @Query("SELECT * FROM sos_events WHERE userId = :userId AND status = 'ACTIVE' LIMIT 1")
    fun observeActiveSosEvent(userId: String): Flow<SosEventEntity?>

    @Query("SELECT COUNT(*) FROM sos_events WHERE userId = :userId AND status = 'ACTIVE'")
    fun observeActiveCountForUser(userId: String): Flow<Int>

    @Query("SELECT * FROM sos_events WHERE id = :id")
    suspend fun getSosEvent(id: String): SosEventEntity?

    @Query("SELECT * FROM sos_events WHERE isSynced = 0 ORDER BY timestamp ASC")
    suspend fun getUnsyncedEvents(): List<SosEventEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(event: SosEventEntity)

    @Update
    suspend fun update(event: SosEventEntity)

    @Query("UPDATE sos_events SET status = :status, resolvedAt = :resolvedAt, updatedAt = :now WHERE id = :id")
    suspend fun updateStatus(id: String, status: SosStatus, resolvedAt: Long?, now: Long = System.currentTimeMillis())

    @Query("UPDATE sos_events SET isSynced = 1, updatedAt = :timestamp WHERE id = :id")
    suspend fun markSynced(id: String, timestamp: Long = System.currentTimeMillis())

    @Query("DELETE FROM sos_events WHERE userId = :userId")
    suspend fun deleteAll(userId: String)
}
