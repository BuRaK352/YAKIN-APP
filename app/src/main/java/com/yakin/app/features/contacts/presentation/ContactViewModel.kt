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

data class ContactFormState(
    val name: String = "",
    val phoneNumber: String = "",
    val isEmergencyBypass: Boolean = false,
    val isLoading: Boolean = false,
    val isSaved: Boolean = false,
    val error: String? = null,
)

@HiltViewModel
class ContactViewModel @Inject constructor(
    private val contactDao: ContactDao,
    private val authRepository: AuthRepository,
    private val syncManager: FirestoreSyncManager,
    @Named("deviceId") private val deviceId: String,
) : ViewModel() {

    val contacts: StateFlow<List<ContactEntity>> = authRepository.observeCurrentUser()
        .flatMapLatest { user ->
            if (user == null) flowOf(emptyList())
            else contactDao.observeContacts(user.uid)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private val _formState = MutableStateFlow(ContactFormState())
    val formState: StateFlow<ContactFormState> = _formState.asStateFlow()

    fun onNameChange(value: String) = _formState.update { it.copy(name = value, error = null) }
    fun onPhoneChange(value: String) = _formState.update { it.copy(phoneNumber = value, error = null) }
    fun onEmergencyBypassChange(value: Boolean) = _formState.update { it.copy(isEmergencyBypass = value) }

    fun saveContact() {
        val state = _formState.value
        if (state.name.isBlank()) {
            _formState.update { it.copy(error = "Name is required") }
            return
        }
        if (state.phoneNumber.isBlank()) {
            _formState.update { it.copy(error = "Phone number is required") }
            return
        }
        viewModelScope.launch {
            _formState.update { it.copy(isLoading = true) }
            runCatching {
                val uid = authRepository.observeCurrentUser().first()?.uid ?: return@launch
                val entity = ContactEntity(
                    id = UUID.randomUUID().toString(),
                    userId = uid,
                    name = state.name,
                    phoneNumber = state.phoneNumber,
                    isApproved = true,
                    isEmergencyBypass = state.isEmergencyBypass,
                    deviceId = deviceId,
                    displayOrder = contacts.value.size,
                )
                contactDao.upsert(entity)
                syncManager.pushContact(entity)
                _formState.update { it.copy(isLoading = false, isSaved = true) }
            }.onFailure {
                _formState.update { it.copy(isLoading = false, error = "Failed to save contact.") }
            }
        }
    }

    fun deleteContact(id: String) {
        viewModelScope.launch {
            contactDao.delete(id)
            syncManager.deleteContact(id)
        }
    }

    fun toggleEmergencyBypass(contact: ContactEntity) {
        viewModelScope.launch {
            val updated = contact.copy(
                isEmergencyBypass = !contact.isEmergencyBypass,
                updatedAt = System.currentTimeMillis(),
            )
            contactDao.upsert(updated)
            syncManager.pushContact(updated)
        }
    }

    fun resetForm() = _formState.update { ContactFormState() }
}
