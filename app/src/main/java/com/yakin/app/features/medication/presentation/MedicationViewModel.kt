package com.yakin.app.features.medication.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.yakin.app.core.services.FirestoreSyncManager
import com.yakin.app.data.local.dao.ActivityDao
import com.yakin.app.data.local.dao.MedicationDao
import com.yakin.app.data.local.dao.MedicationLogDao
import com.yakin.app.data.local.entity.ActivityEntity
import com.yakin.app.data.local.entity.ActivityType
import com.yakin.app.data.local.entity.MedicationEntity
import com.yakin.app.data.local.entity.MedicationLogEntity
import com.yakin.app.data.local.entity.MedicationLogStatus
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

data class MedicationFormState(
    val name: String = "",
    val dosageInstructions: String = "",
    val scheduleTimes: List<String> = emptyList(),
    val isLoading: Boolean = false,
    val isSaved: Boolean = false,
    val error: String? = null,
)

@HiltViewModel
class MedicationViewModel @Inject constructor(
    private val medicationDao: MedicationDao,
    private val medicationLogDao: MedicationLogDao,
    private val activityDao: ActivityDao,
    private val authRepository: AuthRepository,
    private val syncManager: FirestoreSyncManager,
    @Named("deviceId") private val deviceId: String,
) : ViewModel() {

    val medications: StateFlow<List<MedicationEntity>> = authRepository.observeCurrentUser()
        .flatMapLatest { user ->
            if (user == null) flowOf(emptyList())
            else medicationDao.observeActiveMedications(user.uid)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private val _formState = MutableStateFlow(MedicationFormState())
    val formState: StateFlow<MedicationFormState> = _formState.asStateFlow()

    fun loadForEdit(medicationId: String) {
        viewModelScope.launch {
            val med = medicationDao.getMedication(medicationId) ?: return@launch
            _formState.update {
                it.copy(
                    name = med.name,
                    dosageInstructions = med.dosageInstructions ?: "",
                    scheduleTimes = med.scheduleTimes,
                )
            }
        }
    }

    fun onNameChange(value: String) = _formState.update { it.copy(name = value, error = null) }
    fun onDosageChange(value: String) = _formState.update { it.copy(dosageInstructions = value) }

    fun addScheduleTime(time: String) {
        _formState.update { it.copy(scheduleTimes = (it.scheduleTimes + time).sorted()) }
    }

    fun removeScheduleTime(time: String) {
        _formState.update { it.copy(scheduleTimes = it.scheduleTimes - time) }
    }

    fun saveMedication(existingId: String? = null) {
        val state = _formState.value
        if (state.name.isBlank()) {
            _formState.update { it.copy(error = "Medication name is required") }
            return
        }
        viewModelScope.launch {
            _formState.update { it.copy(isLoading = true) }
            runCatching {
                val uid = authRepository.observeCurrentUser().first()?.uid ?: return@launch
                val now = System.currentTimeMillis()
                val entity = if (existingId != null) {
                    val existing = medicationDao.getMedication(existingId)
                    existing?.copy(
                        name = state.name,
                        dosageInstructions = state.dosageInstructions.takeIf { it.isNotBlank() },
                        scheduleTimes = state.scheduleTimes,
                        updatedAt = now,
                        isSynced = false,
                    ) ?: return@launch
                } else {
                    MedicationEntity(
                        id = UUID.randomUUID().toString(),
                        userId = uid,
                        name = state.name,
                        dosageInstructions = state.dosageInstructions.takeIf { it.isNotBlank() },
                        scheduleTimes = state.scheduleTimes,
                        deviceId = deviceId,
                    )
                }
                medicationDao.upsert(entity)
                syncManager.pushMedication(entity)
                _formState.update { it.copy(isLoading = false, isSaved = true) }
            }.onFailure {
                _formState.update { it.copy(isLoading = false, error = "Failed to save. Please try again.") }
            }
        }
    }

    fun deleteMedication(id: String) {
        viewModelScope.launch {
            medicationDao.softDelete(id)
            medicationDao.getMedication(id)?.let { syncManager.pushMedication(it) }
        }
    }

    fun takeMedication(medication: MedicationEntity) {
        viewModelScope.launch {
            val uid = authRepository.observeCurrentUser().first()?.uid ?: return@launch
            val now = System.currentTimeMillis()
            val log = MedicationLogEntity(
                id = UUID.randomUUID().toString(),
                medicationId = medication.id,
                userId = uid,
                scheduledAt = now,
                confirmedAt = now,
                status = MedicationLogStatus.TAKEN,
                confirmedBy = uid,
                deviceId = deviceId,
            )
            medicationLogDao.upsert(log)
            syncManager.pushMedicationLog(log)

            val activity = ActivityEntity(
                id = UUID.randomUUID().toString(),
                userId = uid,
                type = ActivityType.MEDICATION_TAKEN,
                timestamp = now,
                metadata = """{"medicationId":"${medication.id}","name":"${medication.name}"}""",
                deviceId = deviceId,
            )
            activityDao.insert(activity)
            syncManager.pushActivity(activity)
        }
    }

    fun resetForm() = _formState.update { MedicationFormState() }
}
