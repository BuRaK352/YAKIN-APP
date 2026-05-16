package com.yakin.app.features.auth.domain.repository

import com.yakin.app.core.errors.AppResult
import com.yakin.app.data.local.entity.UserRole
import com.yakin.app.features.auth.domain.model.AuthUser
import kotlinx.coroutines.flow.Flow

interface AuthRepository {
    fun observeCurrentUser(): Flow<AuthUser?>
    suspend fun signIn(email: String, password: String): AppResult<AuthUser>
    suspend fun register(email: String, password: String, displayName: String): AppResult<AuthUser>
    suspend fun sendPasswordReset(email: String): AppResult<Unit>
    suspend fun setUserRole(uid: String, role: UserRole): AppResult<Unit>
    suspend fun markOnboardingComplete(uid: String): AppResult<Unit>
    suspend fun signOut()
    fun isSignedIn(): Boolean
}
