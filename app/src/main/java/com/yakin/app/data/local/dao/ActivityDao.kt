package com.yakin.app.data.local.dao

import androidx.room.*
import com.yakin.app.data.local.entity.ActivityEntity
import com.yakin.app.data.local.entity.ActivityType
import kotlinx.coroutines.flow.Flow

@Dao
interface ActivityDao {
    @Query("SELECT * FROM activity_history WHERE userId = :userId ORDER BY timestamp DESC LIMIT :limit")
    fun observeActivity(userId: String, limit: Int = 100): Flow<List<ActivityEntity>>

    @Query("SELECT * FROM activity_history WHERE userId = :userId AND type = :type ORDER BY timestamp DESC LIMIT :limit")
    fun observeActivityByType(userId: String, type: ActivityType, limit: Int = 50): Flow<List<ActivityEntity>>

    @Query("SELECT * FROM activity_history WHERE userId = :userId AND timestamp BETWEEN :from AND :to ORDER BY timestamp DESC")
    suspend fun getActivityInRange(userId: String, from: Long, to: Long): List<ActivityEntity>

    @Query("SELECT * FROM activity_history WHERE isSynced = 0 ORDER BY timestamp ASC LIMIT :batchSize")
    suspend fun getUnsyncedActivity(batchSize: Int = 50): List<ActivityEntity>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(activity: ActivityEntity)

    @Query("UPDATE activity_history SET isSynced = 1, updatedAt = :timestamp WHERE id = :id")
    suspend fun markSynced(id: String, timestamp: Long = System.currentTimeMillis())

    @Query("DELETE FROM activity_history WHERE userId = :userId AND timestamp < :before")
    suspend fun deleteOlderThan(userId: String, before: Long)

    @Query("SELECT COUNT(*) FROM activity_history WHERE userId = :userId AND type = 'CHECK_IN_COMPLETED' AND timestamp BETWEEN :from AND :to")
    fun observeTodayCheckInCount(userId: String, from: Long, to: Long): Flow<Int>

    @Query("DELETE FROM activity_history WHERE userId = :userId")
    suspend fun deleteAll(userId: String)
}
