package com.yakin.app.features.onboarding.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import com.yakin.app.core.constants.AppConstants
import com.yakin.app.data.local.dao.UserDao
import com.yakin.app.data.local.entity.UserEntity
import com.yakin.app.data.local.entity.UserRole
import com.yakin.app.features.auth.domain.repository.AuthRepository
import com.yakin.app.features.onboarding.data.PairingCodeLocalStore
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

data class OnboardingUiState(
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val generatedPairingCode: String? = null,
    val pairingSuccess: Boolean = false,
)

@HiltViewModel
class OnboardingViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val pairingCodeLocalStore: PairingCodeLocalStore,
    private val userDao: UserDao,
    private val firestore: FirebaseFirestore,
) : ViewModel() {

    private val _uiState = MutableStateFlow(OnboardingUiState())
    val uiState: StateFlow<OnboardingUiState> = _uiState.asStateFlow()

    fun generatePairingCode() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            runCatching {
                val uid = authRepository.observeCurrentUser().first()?.uid
                    ?: error("Not signed in")
                val code = (100_000..999_999).random().toString()
                val now = System.currentTimeMillis()
                val expiresAt = now + (AppConstants.PAIRING_CODE_EXPIRY_MINUTES * 60_000L)

                // Write to Firestore; fall back to local store on failure
                try {
                    firestore.collection("caregiver_pairs").document(code).set(
                        mapOf(
                            "recipientId" to uid,
                            "createdAt" to now,
                            "expiresAt" to expiresAt,
                            "claimed" to false,
                        )
                    ).await()
                } catch (_: Exception) {
                    pairingCodeLocalStore.saveCode(uid, code, expiresAt)
                }

                _uiState.update { it.copy(isLoading = false, generatedPairingCode = code) }
            }.onFailure {
                _uiState.update { it.copy(isLoading = false, errorMessage = "Kod oluşturulamadı. Lütfen tekrar deneyin.") }
            }
        }
    }

    fun submitPairingCode(code: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            runCatching {
                val caregiverId = authRepository.observeCurrentUser().first()?.uid
                    ?: error("Not signed in")

                val now = System.currentTimeMillis()

                // Try Firestore first
                val firestorePaired = tryClaimFirestoreCode(code, caregiverId, now)

                if (!firestorePaired) {
                    // Fall back to local store
                    val careRecipientId = pairingCodeLocalStore.findValidCode(code)
                        ?: run {
                            _uiState.update { it.copy(isLoading = false, errorMessage = "Geçersiz veya süresi dolmuş kod. Lütfen tekrar deneyin.") }
                            return@runCatching
                        }
                    updateRoomPairing(caregiverId, careRecipientId, now)
                    pairingCodeLocalStore.savePairedUsers(caregiverId, careRecipientId)
                    pairingCodeLocalStore.clearCode(careRecipientId)
                }

                _uiState.update { it.copy(isLoading = false, pairingSuccess = true) }
            }.onFailure {
                _uiState.update { it.copy(isLoading = false, errorMessage = "Eşleştirme başarısız. Lütfen tekrar deneyin.") }
            }
        }
    }

    private suspend fun tryClaimFirestoreCode(code: String, caregiverId: String, now: Long): Boolean {
        return try {
            val docRef = firestore.collection("caregiver_pairs").document(code)
            val snap = docRef.get().await()
            if (!snap.exists()) return false

            val claimed = snap.getBoolean("claimed") ?: true
            val expiresAt = snap.getLong("expiresAt") ?: 0L
            if (claimed || expiresAt < now) return false

            val careRecipientId = snap.getString("recipientId") ?: return false

            firestore.runBatch { batch ->
                batch.update(docRef, mapOf("claimed" to true, "claimedBy" to caregiverId, "claimedAt" to now))
                batch.set(
                    firestore.collection("users").document(caregiverId),
                    mapOf("pairedUserId" to careRecipientId, "updatedAt" to now),
                    SetOptions.merge(),
                )
                batch.set(
                    firestore.collection("users").document(careRecipientId),
                    mapOf("pairedUserId" to caregiverId, "updatedAt" to now),
                    SetOptions.merge(),
                )
            }.await()

            updateRoomPairing(caregiverId, careRecipientId, now)
            true
        } catch (_: Exception) {
            false
        }
    }

    private suspend fun updateRoomPairing(caregiverId: String, careRecipientId: String, now: Long) {
        val cgUser = userDao.getUser(caregiverId) ?: fetchAndSaveUserFromFirestore(caregiverId)
        cgUser?.let { userDao.upsert(it.copy(pairedUserId = careRecipientId, updatedAt = now)) }
        val crUser = userDao.getUser(careRecipientId) ?: fetchAndSaveUserFromFirestore(careRecipientId)
        crUser?.let { userDao.upsert(it.copy(pairedUserId = caregiverId, updatedAt = now)) }
    }

    private suspend fun fetchAndSaveUserFromFirestore(uid: String): UserEntity? {
        return try {
            val snap = firestore.collection("users").document(uid).get().await()
            if (!snap.exists()) return null
            val displayName = snap.getString("displayName") ?: return null
            val email = snap.getString("email") ?: return null
            val entity = UserEntity(
                userId = uid,
                displayName = displayName,
                email = email,
                role = snap.getString("role")?.let { runCatching { UserRole.valueOf(it) }.getOrNull() }
                    ?: UserRole.CARE_RECIPIENT,
                pairedUserId = snap.getString("pairedUserId"),
                isSynced = true,
                deviceId = snap.getString("deviceId") ?: "",
            )
            userDao.upsert(entity)
            entity
        } catch (_: Exception) {
            null
        }
    }
}
