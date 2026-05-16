package com.yakin.app.features.sos.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.yakin.app.core.services.FirestoreSyncManager
import com.yakin.app.data.local.dao.ActivityDao
import com.yakin.app.data.local.dao.DeviceStatusDao
import com.yakin.app.data.local.dao.SosEventDao
import com.yakin.app.data.local.entity.ActivityEntity
import com.yakin.app.data.local.entity.ActivityType
import com.yakin.app.data.local.entity.SosEventEntity
import com.yakin.app.data.local.entity.SosStatus
import com.yakin.app.features.auth.domain.repository.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject
import javax.inject.Named

data class SosUiState(
    val activeSosEvent: SosEventEntity? = null,
    val countdownSeconds: Int? = null,
)

@HiltViewModel
class SosViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val sosEventDao: SosEventDao,
    private val activityDao: ActivityDao,
    private val deviceStatusDao: DeviceStatusDao,
    private val syncManager: FirestoreSyncManager,
    @Named("deviceId") private val deviceId: String,
) : ViewModel() {

    private val _countdownSeconds = MutableStateFlow<Int?>(null)
    private var countdownJob: Job? = null

    val uiState: StateFlow<SosUiState> = authRepository.observeCurrentUser()
        .flatMapLatest { user ->
            if (user == null) flowOf(SosUiState())
            else sosEventDao.observeActiveSosEvent(user.uid).map { SosUiState(activeSosEvent = it) }
        }
        .combine(_countdownSeconds) { state, countdown ->
            state.copy(countdownSeconds = countdown)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), SosUiState())

    fun startCountdown() {
        if (countdownJob?.isActive == true) return
        countdownJob = viewModelScope.launch {
            for (i in 10 downTo 1) {
                _countdownSeconds.value = i
                delay(1_000L)
            }
            _countdownSeconds.value = null
            triggerSos()
        }
    }

    fun cancelCountdown() {
        countdownJob?.cancel()
        countdownJob = null
        _countdownSeconds.value = null
    }

    private fun triggerSos() {
        viewModelScope.launch {
            val uid = authRepository.observeCurrentUser().first()?.uid ?: return@launch
            val deviceStatus = deviceStatusDao.observeForUser(uid).first()
            val now = System.currentTimeMillis()
            val eventId = UUID.randomUUID().toString()

            val event = SosEventEntity(
                id = eventId,
                userId = uid,
                lat = deviceStatus?.lastKnownLat ?: 0.0,
                lng = deviceStatus?.lastKnownLng ?: 0.0,
                timestamp = now,
                status = SosStatus.ACTIVE,
                triggeredBy = uid,
                deviceId = deviceId,
            )
            sosEventDao.upsert(event)
            syncManager.pushSosEvent(event)

            val activity = ActivityEntity(
                id = UUID.randomUUID().toString(),
                userId = uid,
                type = ActivityType.SOS_TRIGGERED,
                timestamp = now,
                metadata = """{"sosEventId":"$eventId"}""",
                deviceId = deviceId,
            )
            activityDao.insert(activity)
            syncManager.pushActivity(activity)
        }
    }

    fun cancelSos(eventId: String) {
        viewModelScope.launch {
            val uid = authRepository.observeCurrentUser().first()?.uid ?: return@launch
            val now = System.currentTimeMillis()
            sosEventDao.updateStatus(eventId, SosStatus.CANCELLED, resolvedAt = now)
            sosEventDao.getSosEvent(eventId)?.let { syncManager.pushSosEvent(it) }

            val activity = ActivityEntity(
                id = UUID.randomUUID().toString(),
                userId = uid,
                type = ActivityType.SOS_CANCELLED,
                timestamp = now,
                metadata = """{"sosEventId":"$eventId"}""",
                deviceId = deviceId,
            )
            activityDao.insert(activity)
            syncManager.pushActivity(activity)
        }
    }
}
