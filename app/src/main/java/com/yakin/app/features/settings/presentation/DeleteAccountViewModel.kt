package com.yakin.app.features.settings.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.yakin.app.data.local.dao.ActivityDao
import com.yakin.app.data.local.dao.CallLogDao
import com.yakin.app.data.local.dao.ConsentLogDao
import com.yakin.app.data.local.dao.ContactDao
import com.yakin.app.data.local.dao.DeviceStatusDao
import com.yakin.app.data.local.dao.MedicationDao
import com.yakin.app.data.local.dao.MedicationLogDao
import com.yakin.app.data.local.dao.SosEventDao
import com.yakin.app.data.local.dao.UserDao
import com.yakin.app.features.auth.domain.repository.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Named

data class DeleteAccountUiState(
    val isDeleting: Boolean = false,
    val isDeleted: Boolean = false,
    val error: String? = null,
)

@HiltViewModel
class DeleteAccountViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val userDao: UserDao,
    private val medicationDao: MedicationDao,
    private val medicationLogDao: MedicationLogDao,
    private val contactDao: ContactDao,
    private val sosEventDao: SosEventDao,
    private val activityDao: ActivityDao,
    private val callLogDao: CallLogDao,
    private val consentLogDao: ConsentLogDao,
    private val deviceStatusDao: DeviceStatusDao,
    @Named("deviceId") private val deviceId: String,
) : ViewModel() {

    private val _uiState = MutableStateFlow(DeleteAccountUiState())
    val uiState: StateFlow<DeleteAccountUiState> = _uiState.asStateFlow()

    fun deleteAccount() {
        viewModelScope.launch {
            _uiState.value = DeleteAccountUiState(isDeleting = true)
            runCatching {
                val uid = authRepository.observeCurrentUser().first()?.uid
                    ?: throw IllegalStateException("No signed-in user")

                medicationDao.deleteAll(uid)
                medicationLogDao.deleteAll(uid)
                contactDao.deleteAll(uid)
                sosEventDao.deleteAll(uid)
                activityDao.deleteAll(uid)
                callLogDao.deleteAll(uid)
                consentLogDao.deleteAll(uid)
                deviceStatusDao.delete(deviceId)
                userDao.delete(uid)
                authRepository.signOut()

                _uiState.value = DeleteAccountUiState(isDeleted = true)
            }.onFailure {
                _uiState.value = DeleteAccountUiState(error = "Failed to delete account. Please try again.")
            }
        }
    }
}
