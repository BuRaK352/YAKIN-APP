package com.yakin.app.features.dashboard.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.yakin.app.data.local.dao.ActivityDao
import com.yakin.app.data.local.dao.DeviceStatusDao
import com.yakin.app.data.local.dao.MedicationDao
import com.yakin.app.data.local.dao.MedicationLogDao
import com.yakin.app.data.local.dao.SosEventDao
import com.yakin.app.data.local.dao.UserDao
import com.yakin.app.data.local.entity.MedicationLogStatus
import com.yakin.app.features.auth.domain.repository.AuthRepository
import com.google.firebase.firestore.FirebaseFirestore
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import java.util.Calendar
import javax.inject.Inject

data class CaregiverDashboardUiState(
    val recipientName: String = "—",
    val batteryLevel: Int? = null,
    val isOnline: Boolean? = null,
    val todayMedicationCount: Int = 0,
    val todayMedicationTaken: Int = 0,
    val activeSosCount: Int = 0,
    val todayCheckInCount: Int = 0,
    val hasLocation: Boolean = false,
    val pairedUserId: String? = null,
)

@HiltViewModel
class CaregiverDashboardViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val userDao: UserDao,
    private val medicationDao: MedicationDao,
    private val medicationLogDao: MedicationLogDao,
    private val sosEventDao: SosEventDao,
    private val deviceStatusDao: DeviceStatusDao,
    private val activityDao: ActivityDao,
    private val firestore: FirebaseFirestore,
) : ViewModel() {

    val uiState = authRepository.observeCurrentUser()
        .flatMapLatest { caregiver ->
            val recipientId = caregiver?.pairedUserId
            if (recipientId == null) {
                flowOf(CaregiverDashboardUiState())
            } else {
                val todayStart = todayStartMs()
                val todayEnd = todayStart + 86_400_000L

                combine(
                    combine(
                        userDao.observeUser(recipientId).map { it?.displayName ?: "—" },
                        deviceStatusDao.observeForUser(recipientId),
                        medicationDao.observeActiveMedications(recipientId).map { it.size },
                        medicationLogDao.observeForDateRange(recipientId, todayStart, todayEnd)
                            .map { logs -> logs.count { it.status == MedicationLogStatus.TAKEN } },
                        sosEventDao.observeActiveCountForUser(recipientId),
                    ) { name, device, medCount, medTaken, sosCount ->
                        CaregiverDashboardUiState(
                            recipientName = name,
                            batteryLevel = device?.batteryLevel?.takeIf { it >= 0 },
                            isOnline = device?.isOnline,
                            todayMedicationCount = medCount,
                            todayMedicationTaken = medTaken,
                            activeSosCount = sosCount,
                            hasLocation = device?.lastKnownLat != null,
                            pairedUserId = recipientId,
                        )
                    },
                    activityDao.observeTodayCheckInCount(recipientId, todayStart, todayEnd),
                ) { state, checkInCount ->
                    state.copy(todayCheckInCount = checkInCount)
                }
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), CaregiverDashboardUiState())

    fun setLauncherEnabled(enabled: Boolean) {
        viewModelScope.launch {
            runCatching {
                val recipientId = authRepository.observeCurrentUser().first()?.pairedUserId ?: return@launch
                firestore.collection("users").document(recipientId)
                    .update("launcherEnabled", enabled).await()
            }
        }
    }

    private fun todayStartMs(): Long {
        val cal = Calendar.getInstance()
        cal.set(Calendar.HOUR_OF_DAY, 0)
        cal.set(Calendar.MINUTE, 0)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
        return cal.timeInMillis
    }
}
