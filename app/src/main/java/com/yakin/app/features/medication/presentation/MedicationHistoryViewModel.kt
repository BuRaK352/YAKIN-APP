package com.yakin.app.features.medication.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.yakin.app.core.utils.DateUtils
import com.yakin.app.data.local.dao.MedicationDao
import com.yakin.app.data.local.dao.MedicationLogDao
import com.yakin.app.data.local.entity.MedicationEntity
import com.yakin.app.data.local.entity.MedicationLogStatus
import com.yakin.app.features.auth.domain.repository.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

data class MedicationAdherenceItem(
    val medication: MedicationEntity,
    val takenToday: Boolean,
    val pendingToday: Boolean,
)

data class MedicationHistoryUiState(
    val recipientName: String = "—",
    val items: List<MedicationAdherenceItem> = emptyList(),
    val todayTaken: Int = 0,
    val todayTotal: Int = 0,
    val isPaired: Boolean = false,
)

@HiltViewModel
class MedicationHistoryViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val medicationDao: MedicationDao,
    private val medicationLogDao: MedicationLogDao,
) : ViewModel() {

    val uiState = authRepository.observeCurrentUser()
        .flatMapLatest { caregiver ->
            val recipientId = caregiver?.pairedUserId
            if (recipientId == null) {
                flowOf(MedicationHistoryUiState(isPaired = false))
            } else {
                val now = System.currentTimeMillis()
                val todayStart = DateUtils.startOfDayMs(now)
                val todayEnd = DateUtils.endOfDayMs(now)
                combine(
                    medicationDao.observeActiveMedications(recipientId),
                    medicationLogDao.observeForDateRange(recipientId, todayStart, todayEnd),
                ) { medications, logs ->
                    val logsById = logs.groupBy { it.medicationId }
                    val items = medications.map { med ->
                        val medLogs = logsById[med.id] ?: emptyList()
                        MedicationAdherenceItem(
                            medication = med,
                            takenToday = medLogs.any { it.status == MedicationLogStatus.TAKEN },
                            pendingToday = medLogs.isEmpty(),
                        )
                    }
                    MedicationHistoryUiState(
                        items = items,
                        todayTaken = items.count { it.takenToday },
                        todayTotal = items.size,
                        isPaired = true,
                    )
                }
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), MedicationHistoryUiState())
}
