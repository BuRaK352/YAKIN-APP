package com.yakin.app.features.auth.data

import android.content.Context
import android.content.SharedPreferences
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import com.yakin.app.core.errors.AppError
import com.yakin.app.core.errors.AppResult
import com.yakin.app.core.utils.LauncherUtils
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
import kotlinx.coroutines.tasks.await
import java.util.UUID
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Named
import javax.inject.Singleton

@Singleton
class FirebaseAuthRepositoryImpl @Inject constructor(
    @ApplicationContext private val context: Context,
    private val auth: FirebaseAuth,
    private val firestore: FirebaseFirestore,
    private val userDao: UserDao,
    private val prefs: SharedPreferences,
    @Named("deviceId") private val deviceId: String,
) : AuthRepository {

    private val usersCol get() = firestore.collection("users")
    private val currentUidFlow = MutableStateFlow(auth.currentUser?.uid)

    init {
        auth.addAuthStateListener { fbAuth ->
            val uid = fbAuth.currentUser?.uid
            currentUidFlow.value = uid
            if (uid != null) {
                prefs.edit().putString(KEY_CURRENT_USER_ID, uid).apply()
            } else {
                prefs.edit().remove(KEY_CURRENT_USER_ID).apply()
            }
        }
    }

    override fun observeCurrentUser(): Flow<AuthUser?> = currentUidFlow
        .flatMapLatest { uid ->
            if (uid == null) flowOf(null)
            else userDao.observeUser(uid).map { entity ->
                entity?.toAuthUser()
            }
        }

    override suspend fun register(
        email: String,
        password: String,
        displayName: String,
    ): AppResult<AuthUser> = runCatching {
        val result = try {
            auth.createUserWithEmailAndPassword(email, password).await()
        } catch (e: FirebaseAuthWeakPasswordException) {
            throw AppError.AuthError(AppError.AuthReason.WEAK_PASSWORD, e.message ?: "")
        } catch (e: FirebaseAuthUserCollisionException) {
            throw AppError.AuthError(AppError.AuthReason.EMAIL_TAKEN, e.message ?: "")
        } catch (e: FirebaseAuthInvalidCredentialsException) {
            throw AppError.AuthError(AppError.AuthReason.INVALID_CREDENTIALS, e.message ?: "")
        }
        val uid = result.user?.uid ?: throw AppError.AuthError(
            AppError.AuthReason.INVALID_CREDENTIALS, "Registration succeeded but UID is null"
        )

        val entity = UserEntity(
            userId = uid,
            role = UserRole.CARE_RECIPIENT,
            displayName = displayName,
            email = email,
            isSynced = true,
            deviceId = deviceId,
        )
        userDao.upsert(entity)

        usersCol.document(uid).set(entity.toFirestoreMap(), SetOptions.merge()).await()

        currentUidFlow.value = uid
        prefs.edit().putString(KEY_CURRENT_USER_ID, uid).apply()
        entity.toAuthUser()
    }

    override suspend fun signIn(email: String, password: String): AppResult<AuthUser> = runCatching {
        val result = try {
            auth.signInWithEmailAndPassword(email, password).await()
        } catch (e: FirebaseAuthInvalidUserException) {
            throw AppError.AuthError(AppError.AuthReason.USER_NOT_FOUND, e.message ?: "")
        } catch (e: FirebaseAuthInvalidCredentialsException) {
            throw AppError.AuthError(AppError.AuthReason.INVALID_CREDENTIALS, e.message ?: "")
        }
        val uid = result.user?.uid ?: throw AppError.AuthError(
            AppError.AuthReason.INVALID_CREDENTIALS, "Sign-in succeeded but UID is null"
        )

        // Sync Firestore → Room and restore local prefs from cloud state
        val doc = usersCol.document(uid).get().await()
        if (doc.exists()) {
            val entity = doc.toUserEntity()
            if (entity != null) userDao.upsert(entity)

            // Restore onboarding + role flags so SplashScreen routes correctly on any device
            val onboardingComplete = doc.getBoolean("onboardingComplete") ?: false
            if (onboardingComplete) {
                prefs.edit().putBoolean(onboardedKey(uid), true).apply()
            }
            val roleStr = doc.getString("role")
            if (!roleStr.isNullOrEmpty()) {
                prefs.edit().putBoolean(roleSetKey(uid), true).apply()
            }
            val launcherEnabled = doc.getBoolean("launcherEnabled") ?: false
            prefs.edit().putBoolean("launcher_enabled_$uid", launcherEnabled).apply()
            LauncherUtils.setLauncherEnabled(context, launcherEnabled)
        } else {
            // No Firestore doc — user was created before Firebase integration.
            // Bootstrap a profile from the Firebase Auth user object.
            val firebaseUser = result.user!!
            val entity = UserEntity(
                userId = uid,
                displayName = firebaseUser.displayName?.takeIf { it.isNotBlank() }
                    ?: firebaseUser.email?.substringBefore("@") ?: "User",
                email = firebaseUser.email ?: "",
                role = UserRole.CARE_RECIPIENT,
                isSynced = false,
                deviceId = deviceId,
            )
            userDao.upsert(entity)
            usersCol.document(uid).set(entity.toFirestoreMap(), SetOptions.merge()).await()
        }

        currentUidFlow.value = uid
        prefs.edit().putString(KEY_CURRENT_USER_ID, uid).apply()

        userDao.getUser(uid)?.toAuthUser()
            ?: throw AppError.AuthError(AppError.AuthReason.USER_NOT_FOUND, "User profile not found")
    }

    override suspend fun sendPasswordReset(email: String): AppResult<Unit> = runCatching {
        auth.sendPasswordResetEmail(email).await()
    }

    override suspend fun setUserRole(uid: String, role: UserRole): AppResult<Unit> = runCatching {
        val now = System.currentTimeMillis()
        val existing = userDao.getUser(uid) ?: return@runCatching
        val updated = existing.copy(role = role, updatedAt = now)
        userDao.upsert(updated)
        prefs.edit().putBoolean(roleSetKey(uid), true).apply()
        usersCol.document(uid)
            .set(mapOf("role" to role.name, "updatedAt" to now), SetOptions.merge())
            .await()
    }

    override suspend fun markOnboardingComplete(uid: String): AppResult<Unit> = runCatching {
        val now = System.currentTimeMillis()
        prefs.edit().putBoolean(onboardedKey(uid), true).apply()
        usersCol.document(uid)
            .set(mapOf("onboardingComplete" to true, "updatedAt" to now), SetOptions.merge())
            .await()
    }

    override suspend fun signOut() {
        auth.signOut()
        currentUidFlow.value = null
        prefs.edit().remove(KEY_CURRENT_USER_ID).apply()
    }

    override fun isSignedIn(): Boolean = auth.currentUser != null

    // ── Helpers ──────────────────────────────────────────────────────────────

    private fun UserEntity.toAuthUser() = AuthUser(
        uid = userId,
        email = email,
        displayName = displayName,
        role = role.takeIf { prefs.getBoolean(roleSetKey(userId), true) },
        pairedUserId = pairedUserId,
        isOnboarded = prefs.getBoolean(onboardedKey(userId), false),
    )

    private fun UserEntity.toFirestoreMap(): Map<String, Any?> {
        val now = System.currentTimeMillis()
        return mapOf(
            "userId" to userId,
            "displayName" to displayName,
            "email" to email,
            "role" to role.name,
            "pairedUserId" to pairedUserId,
            "onboardingComplete" to false,
            "deviceId" to deviceId,
            "createdAt" to now,
            "updatedAt" to now,
        )
    }

    private fun com.google.firebase.firestore.DocumentSnapshot.toUserEntity(): UserEntity? {
        val uid = getString("userId") ?: id
        val displayName = getString("displayName") ?: return null
        val email = getString("email") ?: return null
        val roleStr = getString("role")
        val role = roleStr?.let { runCatching { UserRole.valueOf(it) }.getOrNull() }
            ?: UserRole.CARE_RECIPIENT
        val pairedUserId = getString("pairedUserId")
        return UserEntity(
            userId = uid,
            displayName = displayName,
            email = email,
            role = role,
            pairedUserId = pairedUserId,
            isSynced = true,
            deviceId = deviceId,
        )
    }

    companion object {
        private const val KEY_CURRENT_USER_ID = "current_user_id"
        private fun onboardedKey(uid: String) = "onboarded_$uid"
        private fun roleSetKey(uid: String) = "role_set_$uid"
    }
}
