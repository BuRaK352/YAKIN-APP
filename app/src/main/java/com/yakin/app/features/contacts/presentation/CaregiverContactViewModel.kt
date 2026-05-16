package com.yakin.app.features.contacts.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.yakin.app.core.services.FirestoreSyncManager
import com.yakin.app.data.local.dao.ContactDao
import com.yakin.app.data.local.entity.ContactEntity
import com.yakin.app.features.auth.domain.repository.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject
import javax.inject.Named

data class CaregiverContactFormState(
    val name: String = "",
    val phone: String = "",
    val isEmergencyBypass: Boolean = false,
    val isLoading: Boolean = false,
    val isSaved: Boolean = false,
    val error: String? = null,
)

@HiltViewModel
class CaregiverContactViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val contactDao: ContactDao,
    private val syncManager: FirestoreSyncManager,
    @Named("deviceId") private val deviceId: String,
) : ViewModel() {

    val contacts: StateFlow<List<ContactEntity>> = authRepository.observeCurrentUser()
        .flatMapLatest { caregiver ->
            val recipientId = caregiver?.pairedUserId
            if (recipientId == null) flowOf(emptyList())
            else contactDao.observeContacts(recipientId)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private val _formState = MutableStateFlow(CaregiverContactFormState())
    val formState: StateFlow<CaregiverContactFormState> = _formState.asStateFlow()

    fun onNameChange(value: String) = _formState.update { it.copy(name = value, error = null) }
    fun onPhoneChange(value: String) = _formState.update { it.copy(phone = value) }
    fun onEmergencyBypassChange(value: Boolean) = _formState.update { it.copy(isEmergencyBypass = value) }
    fun resetForm() = _formState.update { CaregiverContactFormState() }

    fun toggleApproval(contact: ContactEntity) {
        viewModelScope.launch {
            val caregiverId = authRepository.observeCurrentUser().first()?.uid ?: return@launch
            val now = System.currentTimeMillis()
            val approved = !contact.isApproved
            contactDao.setApproval(contact.id, approved, caregiverId)
            syncManager.pushContact(
                contact.copy(
                    isApproved = approved,
                    approvedBy = caregiverId,
                    approvedAt = now,
                    updatedAt = now,
                )
            )
        }
    }

    fun saveContactForRecipient() {
        val state = _formState.value
        if (state.name.isBlank()) {
            _formState.update { it.copy(error = "İsim gereklidir") }
            return
        }
        if (state.phone.isBlank()) {
            _formState.update { it.copy(error = "Telefon numarası gereklidir") }
            return
        }
        viewModelScope.launch {
            _formState.update { it.copy(isLoading = true) }
            runCatching {
                val caregiver = authRepository.observeCurrentUser().first() ?: return@launch
                val recipientId = caregiver.pairedUserId ?: return@launch
                val contact = ContactEntity(
                    id = UUID.randomUUID().toString(),
                    userId = recipientId,
                    caregiverUserId = caregiver.uid,
                    name = state.name.trim(),
                    phoneNumber = state.phone.trim(),
                    isApproved = true,
                    isEmergencyBypass = state.isEmergencyBypass,
                    approvedBy = caregiver.uid,
                    approvedAt = System.currentTimeMillis(),
                    deviceId = deviceId,
                )
                contactDao.upsert(contact)
                syncManager.pushContact(contact)
                _formState.update { it.copy(isLoading = false, isSaved = true) }
            }.onFailure {
                _formState.update { it.copy(isLoading = false, error = "Kaydedilemedi. Tekrar deneyin.") }
            }
        }
    }
}
