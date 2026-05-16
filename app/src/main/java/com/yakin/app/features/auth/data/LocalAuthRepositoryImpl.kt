package com.yakin.app.features.auth.data

import android.content.SharedPreferences
import com.yakin.app.core.errors.AppError
import com.yakin.app.core.errors.AppResult
import com.yakin.app.data.local.dao.UserDao
import com.yakin.app.data.local.entity.UserEntity
import com.yakin.app.data.local.entity.UserRole
import com.yakin.app.features.auth.domain.model.AuthUser
import com.yakin.app.features.auth.domain.repository.AuthRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import java.security.MessageDigest
import java.util.UUID
import javax.inject.Inject
import javax.inject.Named
import javax.inject.Singleton

@Singleton
class LocalAuthRepositoryImpl @Inject constructor(
    private val userDao: UserDao,
    private val prefs: SharedPreferences,
    @Named("deviceId") private val deviceId: String,
) : AuthRepository {

    private val currentUserIdFlow = MutableStateFlow(prefs.getString(KEY_CURRENT_USER_ID, null))

    override fun observeCurrentUser(): Flow<AuthUser?> = currentUserIdFlow
        .flatMapLatest { uid ->
            if (uid == null) flowOf(null)
            else userDao.observeUser(uid).map { entity ->
                entity?.toAuthUser(isOnboarded = prefs.getBoolean(onboardedKey(uid), false))
            }
        }

    override suspend fun signIn(email: String, password: String): AppResult<AuthUser> =
        runCatching {
            val entity = userDao.getUserByEmail(email)
                ?: throw AppError.AuthError(AppError.AuthReason.USER_NOT_FOUND, "No account found for this email")
            val storedHash = prefs.getString(passwordKey(entity.userId), null)
                ?: throw AppError.AuthError(AppError.AuthReason.INVALID_CREDENTIALS, "Invalid credentials")
            if (password.sha256() != storedHash) {
                throw AppError.AuthError(AppError.AuthReason.INVALID_CREDENTIALS, "Invalid credentials")
            }
            prefs.edit().putString(KEY_CURRENT_USER_ID, entity.userId).apply()
            currentUserIdFlow.value = entity.userId
            entity.toAuthUser(isOnboarded = prefs.getBoolean(onboardedKey(entity.userId), false))
        }

    override suspend fun register(
        email: String,
        password: String,
        displayName: String,
    ): AppResult<AuthUser> = runCatching {
        if (userDao.getUserByEmail(email) != null) {
            throw AppError.AuthError(AppError.AuthReason.EMAIL_TAKEN, "An account with this email already exists")
        }
        val uid = UUID.randomUUID().toString()
        val entity = UserEntity(
            userId = uid,
            role = UserRole.CARE_RECIPIENT,
            displayName = displayName,
            email = email,
            isSynced = false,
            deviceId = deviceId,
        )
        userDao.upsert(entity)
        prefs.edit()
            .putString(passwordKey(uid), password.sha256())
            .putString(KEY_CURRENT_USER_ID, uid)
            .putBoolean(roleSetKey(uid), false)  // role not chosen yet
            .apply()
        currentUserIdFlow.value = uid
        entity.toAuthUser(isOnboarded = false)
    }

    override suspend fun sendPasswordReset(email: String): AppResult<Unit> =
        Result.success(Unit)

    override suspend fun setUserRole(uid: String, role: UserRole): AppResult<Unit> =
        runCatching {
            val existing = userDao.getUser(uid) ?: return@runCatching
            userDao.upsert(existing.copy(role = role, updatedAt = System.currentTimeMillis()))
            prefs.edit().putBoolean(roleSetKey(uid), true).apply()
        }

    override suspend fun markOnboardingComplete(uid: String): AppResult<Unit> =
        runCatching {
            prefs.edit().putBoolean(onboardedKey(uid), true).apply()
        }

    override suspend fun signOut() {
        prefs.edit().remove(KEY_CURRENT_USER_ID).apply()
        currentUserIdFlow.value = null
    }

    override fun isSignedIn(): Boolean =
        prefs.getString(KEY_CURRENT_USER_ID, null) != null

    // ── Helpers ──────────────────────────────────────────────────────────────

    private fun UserEntity.toAuthUser(isOnboarded: Boolean) = AuthUser(
        uid = userId,
        email = email,
        displayName = displayName,
        role = if (prefs.getBoolean(roleSetKey(userId), false)) role else null,
        pairedUserId = pairedUserId,
        isOnboarded = isOnboarded,
    )

    private fun String.sha256(): String {
        val bytes = MessageDigest.getInstance("SHA-256").digest(toByteArray())
        return bytes.joinToString("") { "%02x".format(it) }
    }

    companion object {
        private const val KEY_CURRENT_USER_ID = "current_user_id"
        private fun passwordKey(uid: String) = "pwd_$uid"
        private fun onboardedKey(uid: String) = "onboarded_$uid"
        private fun roleSetKey(uid: String) = "role_set_$uid"
    }
}
