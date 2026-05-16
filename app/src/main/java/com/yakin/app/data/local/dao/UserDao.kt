package com.yakin.app.data.local.dao

import androidx.room.*
import com.yakin.app.data.local.entity.UserEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface UserDao {
    @Query("SELECT * FROM users WHERE userId = :userId")
    fun observeUser(userId: String): Flow<UserEntity?>

    @Query("SELECT * FROM users WHERE userId = :userId")
    suspend fun getUser(userId: String): UserEntity?

    @Query("SELECT * FROM users WHERE email = :email LIMIT 1")
    suspend fun getUserByEmail(email: String): UserEntity?

    @Query("SELECT * FROM users WHERE isSynced = 0")
    suspend fun getUnsyncedUsers(): List<UserEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(user: UserEntity)

    @Update
    suspend fun update(user: UserEntity)

    @Query("UPDATE users SET isSynced = 1, updatedAt = :timestamp WHERE userId = :userId")
    suspend fun markSynced(userId: String, timestamp: Long = System.currentTimeMillis())

    @Query("DELETE FROM users WHERE userId = :userId")
    suspend fun delete(userId: String)

    @Query("DELETE FROM users")
    suspend fun deleteAll()
}
