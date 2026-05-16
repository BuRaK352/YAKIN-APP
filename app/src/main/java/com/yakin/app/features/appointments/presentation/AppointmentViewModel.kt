package com.yakin.app.features.appointments.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.yakin.app.core.services.FirestoreSyncManager
import com.yakin.app.data.local.dao.AppointmentDao
import com.yakin.app.data.local.entity.AppointmentEntity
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

data class AppointmentFormState(
    val doctorName: String = "",
    val clinicName: String = "",
    val dateMillis: Long? = null,
    val notes: String = "",
    val reminderEnabled: Boolean = true,
    val isLoading: Boolean = false,
    val isSaved: Boolean = false,
    val error: String? = null,
)

@HiltViewModel
class AppointmentViewModel @Inject constructor(
    private val appointmentDao: AppointmentDao,
    private val authRepository: AuthRepository,
    private val syncManager: FirestoreSyncManager,
    @Named("deviceId") private val deviceId: String,
) : ViewModel() {

    val appointments: StateFlow<List<AppointmentEntity>> = authRepository.observeCurrentUser()
        .flatMapLatest { user ->
            if (user == null) flowOf(emptyList())
            else appointmentDao.observeUpcoming(user.uid)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private val _formState = MutableStateFlow(AppointmentFormState())
    val formState: StateFlow<AppointmentFormState> = _formState.asStateFlow()

    fun loadForEdit(id: String) {
        viewModelScope.launch {
            val appt = appointmentDao.getAppointment(id) ?: return@launch
            _formState.update {
                it.copy(
                    doctorName = appt.doctorName,
                    clinicName = appt.clinicName,
                    dateMillis = appt.appointmentDate,
                    notes = appt.notes,
                    reminderEnabled = appt.reminderEnabled,
                )
            }
        }
    }

    fun onDoctorNameChange(v: String) = _formState.update { it.copy(doctorName = v, error = null) }
    fun onClinicNameChange(v: String) = _formState.update { it.copy(clinicName = v) }
    fun onDateChange(millis: Long?) = _formState.update { it.copy(dateMillis = millis) }
    fun onNotesChange(v: String) = _formState.update { it.copy(notes = v) }
    fun onReminderChange(v: Boolean) = _formState.update { it.copy(reminderEnabled = v) }

    fun saveAppointment(existingId: String? = null) {
        val state = _formState.value
        if (state.doctorName.isBlank()) {
            _formState.update { it.copy(error = "Doktor adı gereklidir") }
            return
        }
        if (state.dateMillis == null) {
            _formState.update { it.copy(error = "Tarih seçiniz") }
            return
        }
        viewModelScope.launch {
            _formState.update { it.copy(isLoading = true) }
            runCatching {
                val uid = authRepository.observeCurrentUser().first()?.uid ?: return@launch
                val entity = if (existingId != null) {
                    val existing = appointmentDao.getAppointment(existingId)
                    existing?.copy(
                        doctorName = state.doctorName,
                        clinicName = state.clinicName,
                        appointmentDate = state.dateMillis,
                        notes = state.notes,
                        reminderEnabled = state.reminderEnabled,
                        isSynced = false,
                        updatedAt = System.currentTimeMillis(),
                    ) ?: return@launch
                } else {
                    AppointmentEntity(
                        id = UUID.randomUUID().toString(),
                        userId = uid,
                        doctorName = state.doctorName,
                        clinicName = state.clinicName,
                        appointmentDate = state.dateMillis,
                        notes = state.notes,
                        reminderEnabled = state.reminderEnabled,
                        deviceId = deviceId,
                    )
                }
                appointmentDao.upsert(entity)
                syncManager.pushAppointment(entity)
                _formState.update { it.copy(isLoading = false, isSaved = true) }
            }.onFailure {
                _formState.update { it.copy(isLoading = false, error = "Kaydedilemedi. Tekrar deneyin.") }
            }
        }
    }

    fun deleteAppointment(id: String) {
        viewModelScope.launch {
            appointmentDao.delete(id)
            syncManager.deleteAppointment(id)
        }
    }

    fun resetForm() = _formState.update { AppointmentFormState() }
}
