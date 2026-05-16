package com.yakin.app.features.settings.presentation

import android.content.SharedPreferences
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.yakin.app.data.local.dao.DeviceStatusDao
import com.yakin.app.features.auth.domain.repository.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject
import javax.inject.Named

private const val PREF_LAUNCHER_ENABLED_PREFIX = "launcher_enabled_"

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val prefs: SharedPreferences,
    private val authRepository: AuthRepository,
    private val deviceStatusDao: DeviceStatusDao,
    @Named("deviceId") private val deviceId: String,
) : ViewModel() {

    private val _fallDetectionEnabled = MutableStateFlow(
        prefs.getBoolean(PREF_FALL_DETECTION_ENABLED, true)
    )
    val fallDetectionEnabled: StateFlow<Boolean> = _fallDetectionEnabled.asStateFlow()

    private val _geofenceEnabled = MutableStateFlow(
        prefs.getBoolean(PREF_GEOFENCE_ENABLED, false)
    )
    val geofenceEnabled: StateFlow<Boolean> = _geofenceEnabled.asStateFlow()

    private val _hydrationEnabled = MutableStateFlow(
        prefs.getBoolean(PREF_HYDRATION_ENABLED, true)
    )
    val hydrationEnabled: StateFlow<Boolean> = _hydrationEnabled.asStateFlow()

    private val _launcherEnabled = MutableStateFlow(false)
    val launcherEnabled: StateFlow<Boolean> = _launcherEnabled.asStateFlow()

    init {
        viewModelScope.launch {
            authRepository.observeCurrentUser().collect { user ->
                if (user != null) {
                    _launcherEnabled.value = prefs.getBoolean("$PREF_LAUNCHER_ENABLED_PREFIX${user.uid}", false)
                }
            }
        }
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    val lastKnownLocation = authRepository.observeCurrentUser()
        .flatMapLatest { user ->
            if (user == null) flowOf(null)
            else deviceStatusDao.observeForUser(user.uid)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    fun setFallDetectionEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(PREF_FALL_DETECTION_ENABLED, enabled).apply()
        _fallDetectionEnabled.value = enabled
    }

    suspend fun setGeofenceEnabled(enabled: Boolean) {
        if (enabled) {
            val uid = authRepository.observeCurrentUser().first()?.uid
            val status = if (uid != null) deviceStatusDao.observeForUser(uid).first() else null
            val lat = status?.lastKnownLat ?: 0.0
            val lng = status?.lastKnownLng ?: 0.0
            prefs.edit()
                .putBoolean(PREF_GEOFENCE_ENABLED, true)
                .putFloat(PREF_GEOFENCE_HOME_LAT, lat.toFloat())
                .putFloat(PREF_GEOFENCE_HOME_LNG, lng.toFloat())
                .apply()
        } else {
            prefs.edit().putBoolean(PREF_GEOFENCE_ENABLED, false).apply()
        }
        _geofenceEnabled.value = enabled
    }

    fun setHydrationEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(PREF_HYDRATION_ENABLED, enabled).apply()
        _hydrationEnabled.value = enabled
    }

    private val _launcherIconSize = MutableStateFlow(
        prefs.getString(PREF_LAUNCHER_ICON_SIZE, "medium") ?: "medium"
    )
    val launcherIconSize: StateFlow<String> = _launcherIconSize.asStateFlow()

    private val _launcherGridColumns = MutableStateFlow(
        prefs.getInt(PREF_LAUNCHER_GRID_COLUMNS, 2)
    )
    val launcherGridColumns: StateFlow<Int> = _launcherGridColumns.asStateFlow()

    fun setLauncherEnabled(uid: String, enabled: Boolean) {
        prefs.edit().putBoolean("$PREF_LAUNCHER_ENABLED_PREFIX$uid", enabled).apply()
        _launcherEnabled.value = enabled
    }

    fun setLauncherIconSize(size: String) {
        prefs.edit().putString(PREF_LAUNCHER_ICON_SIZE, size).apply()
        _launcherIconSize.value = size
    }

    fun setLauncherGridColumns(columns: Int) {
        prefs.edit().putInt(PREF_LAUNCHER_GRID_COLUMNS, columns).apply()
        _launcherGridColumns.value = columns
    }

    companion object {
        const val PREF_FALL_DETECTION_ENABLED = "fall_detection_enabled"
        const val PREF_GEOFENCE_ENABLED = "geofence_enabled"
        const val PREF_GEOFENCE_HOME_LAT = "geofence_home_lat"
        const val PREF_GEOFENCE_HOME_LNG = "geofence_home_lng"
        const val PREF_HYDRATION_ENABLED = "hydration_reminders_enabled"
        const val PREF_LAUNCHER_ICON_SIZE = "launcher_icon_size"
        const val PREF_LAUNCHER_GRID_COLUMNS = "launcher_grid_columns"
    }
}
