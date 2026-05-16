package com.yakin.app.core.services

import android.util.Log
import com.google.firebase.firestore.DocumentChange
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.SetOptions
import com.yakin.app.core.constants.FirestoreConstants
import com.yakin.app.data.local.dao.ActivityDao
import com.yakin.app.data.local.dao.AppointmentDao
import com.yakin.app.data.local.dao.ContactDao
import com.yakin.app.data.local.dao.MedicationDao
import com.yakin.app.data.local.dao.MedicationLogDao
import com.yakin.app.data.local.dao.SosEventDao
import com.yakin.app.data.local.dao.UserDao
import com.yakin.app.data.local.entity.ActivityEntity
import com.yakin.app.data.local.entity.ActivityType
import com.yakin.app.data.local.entity.AppointmentEntity
import com.yakin.app.data.local.entity.ContactEntity
import com.yakin.app.data.local.entity.MedicationEntity
import com.yakin.app.data.local.entity.MedicationLogEntity
import com.yakin.app.data.local.entity.MedicationLogStatus
import com.yakin.app.data.local.entity.SosEventEntity
import com.yakin.app.data.local.entity.SosStatus
import com.yakin.app.data.local.entity.UserEntity
import com.yakin.app.data.local.entity.UserRole
import com.yakin.app.features.auth.domain.repository.AuthRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Mirrors data between Firestore and the local Room database for the
 * currently signed-in user and (if present) their paired counterpart.
 *
 * Push helpers (pushMedication, pushContact, ...) are called by ViewModels
 * after they upsert into Room — they fire-and-forget into Firestore.
 *
 * Listeners attached in [start] watch Firestore for changes scoped to the
 * "shared" userId (the care recipient's uid) and write incoming docs back
 * into Room so the other phone sees them.
 */
@Singleton
class FirestoreSyncManager @Inject constructor(
    private val firestore: FirebaseFirestore,
    private val authRepository: AuthRepository,
    private val userDao: UserDao,
    private val medicationDao: MedicationDao,
    private val medicationLogDao: MedicationLogDao,
    private val contactDao: ContactDao,
    private val appointmentDao: AppointmentDao,
    private val sosEventDao: SosEventDao,
    private val activityDao: ActivityDao,
) {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val listeners = mutableListOf<ListenerRegistration>()
    private var watchJob: Job? = null
    private var currentUid: String? = null
    private var currentTargetId: String? = null
    private var currentRole: UserRole? = null

    fun start() {
        if (watchJob != null) return
        watchJob = scope.launch {
            authRepository.observeCurrentUser()
                .distinctUntilChanged { a, b ->
                    a?.uid == b?.uid && a?.pairedUserId == b?.pairedUserId && a?.role == b?.role
                }
                .collect { user ->
                    if (user == null) {
                        clearListeners()
                        currentUid = null
                        currentTargetId = null
                        currentRole = null
                        return@collect
                    }
                    val target = if (user.role == UserRole.CAREGIVER) user.pairedUserId else user.uid
                    if (user.uid == currentUid && target == currentTargetId && user.role == currentRole) {
                        return@collect
                    }
                    currentUid = user.uid
                    currentTargetId = target
                    currentRole = user.role
                    attachListeners(ownUid = user.uid, sharedUid = target)
                }
        }
    }

    private fun clearListeners() {
        listeners.forEach { it.remove() }
        listeners.clear()
    }

    private fun attachListeners(ownUid: String, sharedUid: String?) {
        clearListeners()

        // Always mirror own user doc → Room (catches pairing updates from the other side).
        listeners += firestore.collection(FirestoreConstants.COLLECTION_USERS)
            .document(ownUid)
            .addSnapshotListener { snap, err ->
                if (err != null || snap == null || !snap.exists()) return@addSnapshotListener
                scope.launch { mergeUserDoc(snap) }
            }

        if (sharedUid == null) return

        // Also mirror the paired user's doc so each side sees role/displayName changes.
        if (sharedUid != ownUid) {
            listeners += firestore.collection(FirestoreConstants.COLLECTION_USERS)
                .document(sharedUid)
                .addSnapshotListener { snap, err ->
                    if (err != null || snap == null || !snap.exists()) return@addSnapshotListener
                    scope.launch { mergeUserDoc(snap) }
                }
        }

        listeners += firestore.collection(FirestoreConstants.COLLECTION_MEDICATIONS)
            .whereEqualTo("userId", sharedUid)
            .addSnapshotListener { qs, err ->
                if (err != null || qs == null) return@addSnapshotListener
                scope.launch {
                    qs.documents.forEach { d -> d.toMedicationEntity()?.let { medicationDao.upsert(it) } }
                }
            }

        listeners += firestore.collection(FirestoreConstants.COLLECTION_MEDICATION_LOGS)
            .whereEqualTo("userId", sharedUid)
            .addSnapshotListener { qs, err ->
                if (err != null || qs == null) return@addSnapshotListener
                scope.launch {
                    qs.documents.forEach { d -> d.toMedicationLogEntity()?.let { medicationLogDao.upsert(it) } }
                }
            }

        listeners += firestore.collection(FirestoreConstants.COLLECTION_CONTACTS)
            .whereEqualTo("userId", sharedUid)
            .addSnapshotListener { qs, err ->
                if (err != null || qs == null) return@addSnapshotListener
                scope.launch {
                    qs.documentChanges.forEach { change ->
                        val docId = change.document.id
                        if (change.type == DocumentChange.Type.REMOVED) {
                            contactDao.delete(docId)
                        } else {
                            change.document.toContactEntity()?.let { contactDao.upsert(it) }
                        }
                    }
                }
            }

        listeners += firestore.collection(COLLECTION_APPOINTMENTS)
            .whereEqualTo("userId", sharedUid)
            .addSnapshotListener { qs, err ->
                if (err != null || qs == null) return@addSnapshotListener
                scope.launch {
                    qs.documentChanges.forEach { change ->
                        val docId = change.document.id
                        if (change.type == DocumentChange.Type.REMOVED) {
                            appointmentDao.delete(docId)
                        } else {
                            change.document.toAppointmentEntity()?.let { appointmentDao.upsert(it) }
                        }
                    }
                }
            }

        listeners += firestore.collection(FirestoreConstants.COLLECTION_SOS_EVENTS)
            .whereEqualTo("userId", sharedUid)
            .addSnapshotListener { qs, err ->
                if (err != null || qs == null) return@addSnapshotListener
                scope.launch {
                    qs.documents.forEach { d -> d.toSosEventEntity()?.let { sosEventDao.upsert(it) } }
                }
            }

        listeners += firestore.collection(FirestoreConstants.COLLECTION_ACTIVITY)
            .whereEqualTo("userId", sharedUid)
            .addSnapshotListener { qs, err ->
                if (err != null || qs == null) return@addSnapshotListener
                scope.launch {
                    qs.documents.forEach { d -> d.toActivityEntity()?.let { activityDao.insert(it) } }
                }
            }
    }

    // ── Push helpers (fire-and-forget) ────────────────────────────────────

    fun pushMedication(entity: MedicationEntity) = pushDoc(
        FirestoreConstants.COLLECTION_MEDICATIONS, entity.id, entity.toFirestoreMap()
    )

    fun pushMedicationLog(entity: MedicationLogEntity) = pushDoc(
        FirestoreConstants.COLLECTION_MEDICATION_LOGS, entity.id, entity.toFirestoreMap()
    )

    fun pushContact(entity: ContactEntity) = pushDoc(
        FirestoreConstants.COLLECTION_CONTACTS, entity.id, entity.toFirestoreMap()
    )

    fun pushAppointment(entity: AppointmentEntity) = pushDoc(
        COLLECTION_APPOINTMENTS, entity.id, entity.toFirestoreMap()
    )

    fun pushSosEvent(entity: SosEventEntity) = pushDoc(
        FirestoreConstants.COLLECTION_SOS_EVENTS, entity.id, entity.toFirestoreMap()
    )

    fun pushActivity(entity: ActivityEntity) = pushDoc(
        FirestoreConstants.COLLECTION_ACTIVITY, entity.id, entity.toFirestoreMap()
    )

    fun deleteMedication(id: String) = deleteDoc(FirestoreConstants.COLLECTION_MEDICATIONS, id)
    fun deleteContact(id: String) = deleteDoc(FirestoreConstants.COLLECTION_CONTACTS, id)
    fun deleteAppointment(id: String) = deleteDoc(COLLECTION_APPOINTMENTS, id)

    private fun pushDoc(collection: String, id: String, data: Map<String, Any?>) {
        scope.launch {
            try {
                firestore.collection(collection).document(id).set(data, SetOptions.merge()).await()
            } catch (e: Exception) {
                Log.w(TAG, "pushDoc $collection/$id failed: ${e.message}")
            }
        }
    }

    private fun deleteDoc(collection: String, id: String) {
        scope.launch {
            try {
                firestore.collection(collection).document(id).delete().await()
            } catch (e: Exception) {
                Log.w(TAG, "deleteDoc $collection/$id failed: ${e.message}")
            }
        }
    }

    // ── Entity ↔ Firestore mappers ───────────────────────────────────────

    private fun MedicationEntity.toFirestoreMap(): Map<String, Any?> = mapOf(
        "id" to id,
        "userId" to userId,
        "caregiverUserId" to caregiverUserId,
        "name" to name,
        "scheduleTimes" to scheduleTimes,
        "dosageInstructions" to dosageInstructions,
        "photoUri" to photoUri,
        "isActive" to isActive,
        "createdAt" to createdAt,
        "updatedAt" to updatedAt,
        "deviceId" to deviceId,
    )

    private fun DocumentSnapshot.toMedicationEntity(): MedicationEntity? {
        val id = getString("id") ?: this.id
        val userId = getString("userId") ?: return null
        val name = getString("name") ?: return null
        @Suppress("UNCHECKED_CAST")
        val schedule = (get("scheduleTimes") as? List<String>) ?: emptyList()
        return MedicationEntity(
            id = id,
            userId = userId,
            caregiverUserId = getString("caregiverUserId"),
            name = name,
            scheduleTimes = schedule,
            dosageInstructions = getString("dosageInstructions"),
            photoUri = getString("photoUri"),
            isActive = getBoolean("isActive") ?: true,
            createdAt = getLong("createdAt") ?: System.currentTimeMillis(),
            isSynced = true,
            updatedAt = getLong("updatedAt") ?: System.currentTimeMillis(),
            deviceId = getString("deviceId") ?: "",
        )
    }

    private fun MedicationLogEntity.toFirestoreMap(): Map<String, Any?> = mapOf(
        "id" to id,
        "medicationId" to medicationId,
        "userId" to userId,
        "caregiverUserId" to caregiverUserId,
        "scheduledAt" to scheduledAt,
        "confirmedAt" to confirmedAt,
        "status" to status.name,
        "confirmedBy" to confirmedBy,
        "updatedAt" to updatedAt,
        "deviceId" to deviceId,
    )

    private fun DocumentSnapshot.toMedicationLogEntity(): MedicationLogEntity? {
        val id = getString("id") ?: this.id
        val medicationId = getString("medicationId") ?: return null
        val userId = getString("userId") ?: return null
        val statusStr = getString("status") ?: return null
        val status = runCatching { MedicationLogStatus.valueOf(statusStr) }.getOrNull() ?: return null
        return MedicationLogEntity(
            id = id,
            medicationId = medicationId,
            userId = userId,
            caregiverUserId = getString("caregiverUserId"),
            scheduledAt = getLong("scheduledAt") ?: 0L,
            confirmedAt = getLong("confirmedAt"),
            status = status,
            confirmedBy = getString("confirmedBy"),
            isSynced = true,
            updatedAt = getLong("updatedAt") ?: System.currentTimeMillis(),
            deviceId = getString("deviceId") ?: "",
        )
    }

    private fun ContactEntity.toFirestoreMap(): Map<String, Any?> = mapOf(
        "id" to id,
        "userId" to userId,
        "caregiverUserId" to caregiverUserId,
        "name" to name,
        "phoneNumber" to phoneNumber,
        "photoUri" to photoUri,
        "isApproved" to isApproved,
        "isEmergencyBypass" to isEmergencyBypass,
        "approvedBy" to approvedBy,
        "approvedAt" to approvedAt,
        "displayOrder" to displayOrder,
        "updatedAt" to updatedAt,
        "deviceId" to deviceId,
    )

    private fun DocumentSnapshot.toContactEntity(): ContactEntity? {
        val id = getString("id") ?: this.id
        val userId = getString("userId") ?: return null
        val name = getString("name") ?: return null
        val phone = getString("phoneNumber") ?: return null
        return ContactEntity(
            id = id,
            userId = userId,
            caregiverUserId = getString("caregiverUserId"),
            name = name,
            phoneNumber = phone,
            photoUri = getString("photoUri"),
            isApproved = getBoolean("isApproved") ?: false,
            isEmergencyBypass = getBoolean("isEmergencyBypass") ?: false,
            approvedBy = getString("approvedBy"),
            approvedAt = getLong("approvedAt"),
            displayOrder = (getLong("displayOrder") ?: 0L).toInt(),
            isSynced = true,
            updatedAt = getLong("updatedAt") ?: System.currentTimeMillis(),
            deviceId = getString("deviceId") ?: "",
        )
    }

    private fun AppointmentEntity.toFirestoreMap(): Map<String, Any?> = mapOf(
        "id" to id,
        "userId" to userId,
        "doctorName" to doctorName,
        "clinicName" to clinicName,
        "appointmentDate" to appointmentDate,
        "notes" to notes,
        "reminderEnabled" to reminderEnabled,
        "updatedAt" to updatedAt,
        "deviceId" to deviceId,
    )

    private fun DocumentSnapshot.toAppointmentEntity(): AppointmentEntity? {
        val id = getString("id") ?: this.id
        val userId = getString("userId") ?: return null
        val doctorName = getString("doctorName") ?: return null
        val date = getLong("appointmentDate") ?: return null
        return AppointmentEntity(
            id = id,
            userId = userId,
            doctorName = doctorName,
            clinicName = getString("clinicName") ?: "",
            appointmentDate = date,
            notes = getString("notes") ?: "",
            reminderEnabled = getBoolean("reminderEnabled") ?: true,
            isSynced = true,
            updatedAt = getLong("updatedAt") ?: System.currentTimeMillis(),
            deviceId = getString("deviceId") ?: "",
        )
    }

    private fun SosEventEntity.toFirestoreMap(): Map<String, Any?> = mapOf(
        "id" to id,
        "userId" to userId,
        "caregiverUserId" to caregiverUserId,
        "lat" to lat,
        "lng" to lng,
        "accuracy" to accuracy,
        "timestamp" to timestamp,
        "status" to status.name,
        "triggeredBy" to triggeredBy,
        "resolvedAt" to resolvedAt,
        "resolvedBy" to resolvedBy,
        "notes" to notes,
        "updatedAt" to updatedAt,
        "deviceId" to deviceId,
    )

    private fun DocumentSnapshot.toSosEventEntity(): SosEventEntity? {
        val id = getString("id") ?: this.id
        val userId = getString("userId") ?: return null
        val statusStr = getString("status") ?: "ACTIVE"
        val status = runCatching { SosStatus.valueOf(statusStr) }.getOrNull() ?: SosStatus.ACTIVE
        return SosEventEntity(
            id = id,
            userId = userId,
            caregiverUserId = getString("caregiverUserId"),
            lat = getDouble("lat") ?: 0.0,
            lng = getDouble("lng") ?: 0.0,
            accuracy = (getDouble("accuracy") ?: 0.0).toFloat(),
            timestamp = getLong("timestamp") ?: System.currentTimeMillis(),
            status = status,
            triggeredBy = getString("triggeredBy") ?: "USER",
            resolvedAt = getLong("resolvedAt"),
            resolvedBy = getString("resolvedBy"),
            notes = getString("notes"),
            isSynced = true,
            updatedAt = getLong("updatedAt") ?: System.currentTimeMillis(),
            deviceId = getString("deviceId") ?: "",
        )
    }

    private fun ActivityEntity.toFirestoreMap(): Map<String, Any?> = mapOf(
        "id" to id,
        "userId" to userId,
        "caregiverUserId" to caregiverUserId,
        "type" to type.name,
        "timestamp" to timestamp,
        "metadata" to metadata,
        "updatedAt" to updatedAt,
        "deviceId" to deviceId,
    )

    private fun DocumentSnapshot.toActivityEntity(): ActivityEntity? {
        val id = getString("id") ?: this.id
        val userId = getString("userId") ?: return null
        val typeStr = getString("type") ?: return null
        val type = runCatching { ActivityType.valueOf(typeStr) }.getOrNull() ?: return null
        return ActivityEntity(
            id = id,
            userId = userId,
            caregiverUserId = getString("caregiverUserId"),
            type = type,
            timestamp = getLong("timestamp") ?: System.currentTimeMillis(),
            metadata = getString("metadata") ?: "{}",
            isSynced = true,
            updatedAt = getLong("updatedAt") ?: System.currentTimeMillis(),
            deviceId = getString("deviceId") ?: "",
        )
    }

    private suspend fun mergeUserDoc(snap: DocumentSnapshot) {
        val incoming = snap.toUserEntity() ?: return
        val existing = userDao.getUser(incoming.userId)
        // Don't overwrite a locally newer write (e.g. a role change that hasn't reached the
        // Firestore snapshot yet). Equal timestamps still merge so initial sync wins.
        if (existing != null && existing.updatedAt > incoming.updatedAt) return
        userDao.upsert(incoming)
    }

    private fun DocumentSnapshot.toUserEntity(): UserEntity? {
        val uid = getString("userId") ?: this.id
        val displayName = getString("displayName") ?: return null
        val email = getString("email") ?: return null
        val role = getString("role")?.let { runCatching { UserRole.valueOf(it) }.getOrNull() }
            ?: UserRole.CARE_RECIPIENT
        return UserEntity(
            userId = uid,
            displayName = displayName,
            email = email,
            role = role,
            pairedUserId = getString("pairedUserId"),
            fcmToken = getString("fcmToken"),
            isActive = getBoolean("isActive") ?: true,
            createdAt = getLong("createdAt") ?: System.currentTimeMillis(),
            isSynced = true,
            updatedAt = getLong("updatedAt") ?: System.currentTimeMillis(),
            deviceId = getString("deviceId") ?: "",
        )
    }

    companion object {
        private const val TAG = "FirestoreSyncManager"
        // Appointments aren't in FirestoreConstants — added here for the sync layer.
        private const val COLLECTION_APPOINTMENTS = "appointments"
    }
}
