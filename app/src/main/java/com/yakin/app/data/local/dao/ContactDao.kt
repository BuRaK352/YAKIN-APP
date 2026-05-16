package com.yakin.app.data.local.dao

import androidx.room.*
import com.yakin.app.data.local.entity.ContactEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ContactDao {
    @Query("SELECT * FROM contacts WHERE userId = :userId ORDER BY displayOrder ASC, name ASC")
    fun observeContacts(userId: String): Flow<List<ContactEntity>>

    @Query("SELECT * FROM contacts WHERE userId = :userId AND isApproved = 1 ORDER BY displayOrder ASC")
    fun observeApprovedContacts(userId: String): Flow<List<ContactEntity>>

    @Query("SELECT * FROM contacts WHERE userId = :userId AND isEmergencyBypass = 1")
    suspend fun getEmergencyBypassContacts(userId: String): List<ContactEntity>

    @Query("SELECT * FROM contacts WHERE phoneNumber = :phone AND userId = :userId LIMIT 1")
    suspend fun getContactByPhone(phone: String, userId: String): ContactEntity?

    @Query("SELECT * FROM contacts WHERE isSynced = 0")
    suspend fun getUnsyncedContacts(): List<ContactEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(contact: ContactEntity)

    @Update
    suspend fun update(contact: ContactEntity)

    @Query("UPDATE contacts SET isApproved = :approved, approvedBy = :approvedBy, approvedAt = :now, isSynced = 0, updatedAt = :now WHERE id = :id")
    suspend fun setApproval(id: String, approved: Boolean, approvedBy: String, now: Long = System.currentTimeMillis())

    @Query("UPDATE contacts SET isSynced = 1, updatedAt = :timestamp WHERE id = :id")
    suspend fun markSynced(id: String, timestamp: Long = System.currentTimeMillis())

    @Query("DELETE FROM contacts WHERE id = :id")
    suspend fun delete(id: String)

    @Query("DELETE FROM contacts WHERE userId = :userId")
    suspend fun deleteAll(userId: String)
}
