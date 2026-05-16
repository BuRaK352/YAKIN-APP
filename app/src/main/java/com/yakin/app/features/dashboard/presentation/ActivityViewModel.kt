package com.yakin.app.features.dashboard.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.yakin.app.data.local.dao.ActivityDao
import com.yakin.app.data.local.entity.ActivityEntity
import com.yakin.app.features.auth.domain.repository.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@HiltViewModel
class ActivityViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val activityDao: ActivityDao,
) : ViewModel() {

    val activities = authRepository.observeCurrentUser()
        .flatMapLatest { user ->
            if (user == null) flowOf(emptyList<ActivityEntity>())
            else activityDao.observeActivity(user.uid, limit = 50)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
}
