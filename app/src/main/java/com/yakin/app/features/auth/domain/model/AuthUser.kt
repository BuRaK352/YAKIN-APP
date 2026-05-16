package com.yakin.app.features.auth.domain.model

import com.yakin.app.data.local.entity.UserRole

data class AuthUser(
    val uid: String,
    val email: String,
    val displayName: String,
    val role: UserRole?,
    val pairedUserId: String?,
    val isOnboarded: Boolean,
)
