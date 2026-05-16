package com.yakin.app.features.checkin.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.yakin.app.core.utils.TextToSpeechManager
import com.yakin.app.data.local.dao.ActivityDao
import com.yakin.app.data.local.entity.ActivityEntity
import com.yakin.app.data.local.entity.ActivityType
import com.yakin.app.features.auth.domain.repository.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject
import javax.inject.Named

data class CheckInUiState(
    val todayCount: Int = 0,
    val lastCheckInMs: Long? = null,
    val isLoading: Boolean = false,
)

@HiltViewModel
class CheckInViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val activityDao: ActivityDao,
    private val tts: TextToSpeechManager,
    @Named("deviceId") private val deviceId: String,
) : ViewModel() {

    private val _isLoading = MutableStateFlow(false)

    val uiState: StateFlow<CheckInUiState> = authRepository.observeCurrentUser()
        .flatMapLatest { user ->
            if (user == null) flowOf(CheckInUiState())
            else {
                val startOfDay = startOfDayMs()
                val endOfDay = startOfDay + 24 * 60 * 60 * 1000L - 1
                combine(
                    activityDao.observeTodayCheckInCount(user.uid, startOfDay, endOfDay),
                    activityDao.observeActivityByType(user.uid, ActivityType.CHECK_IN_COMPLETED, 1)
                        .map { it.firstOrNull()?.timestamp },
                    _isLoading,
                ) { count, lastMs, loading ->
                    CheckInUiState(todayCount = count, lastCheckInMs = lastMs, isLoading = loading)
                }
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), CheckInUiState())

    fun checkIn() {
        viewModelScope.launch {
            val uid = authRepository.observeCurrentUser().first()?.uid ?: return@launch
            _isLoading.update { true }
            activityDao.insert(
                ActivityEntity(
                    id = UUID.randomUUID().toString(),
                    userId = uid,
                    type = ActivityType.CHECK_IN_COMPLETED,
                    timestamp = System.currentTimeMillis(),
                    metadata = "{}",
                    deviceId = deviceId,
                )
            )
            tts.speak("Check-in complete. Your caregiver has been notified.")
            _isLoading.update { false }
        }
    }

    private fun startOfDayMs(): Long {
        val cal = java.util.Calendar.getInstance()
        cal.set(java.util.Calendar.HOUR_OF_DAY, 0)
        cal.set(java.util.Calendar.MINUTE, 0)
        cal.set(java.util.Calendar.SECOND, 0)
        cal.set(java.util.Calendar.MILLISECOND, 0)
        return cal.timeInMillis
    }
}
