package com.yakin.app.features.dashboard.presentation

import android.content.SharedPreferences
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.yakin.app.core.utils.DateUtils
import com.yakin.app.data.local.dao.ActivityDao
import com.yakin.app.data.local.entity.ActivityEntity
import com.yakin.app.data.local.entity.ActivityType
import com.yakin.app.features.auth.domain.repository.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject
import javax.inject.Named

@HiltViewModel
class CareRecipientHomeViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val activityDao: ActivityDao,
    private val prefs: SharedPreferences,
    @Named("deviceId") private val deviceId: String,
) : ViewModel() {

    val isLauncherSetupNeeded: StateFlow<Boolean> = authRepository.observeCurrentUser()
        .map { user ->
            val uid = user?.uid ?: return@map false
            prefs.getBoolean("launcher_enabled_$uid", false)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), false)

    val hasCheckedInToday = authRepository.observeCurrentUser()
        .flatMapLatest { user ->
            if (user == null) {
                flowOf(false)
            } else {
                val now = System.currentTimeMillis()
                val from = DateUtils.startOfDayMs(now)
                val to = DateUtils.endOfDayMs(now)
                activityDao.observeTodayCheckInCount(user.uid, from, to).map { it > 0 }
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), false)

    fun confirmCheckIn() {
        viewModelScope.launch {
            val uid = authRepository.observeCurrentUser()
                .stateIn(viewModelScope, SharingStarted.Eagerly, null)
                .value?.uid ?: return@launch
            activityDao.insert(
                ActivityEntity(
                    id = UUID.randomUUID().toString(),
                    userId = uid,
                    type = ActivityType.CHECK_IN_COMPLETED,
                    timestamp = System.currentTimeMillis(),
                    deviceId = deviceId,
                )
            )
        }
    }
}
