package com.yakin.app.features.auth.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.yakin.app.core.errors.AppError
import com.yakin.app.data.local.entity.UserRole
import com.yakin.app.features.auth.domain.model.AuthUser
import com.yakin.app.features.auth.domain.repository.AuthRepository
import com.yakin.app.features.auth.domain.usecase.RegisterUseCase
import com.yakin.app.features.auth.domain.usecase.SignInUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class AuthUiState(
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val fieldError: Map<String, String> = emptyMap(),
)

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val signInUseCase: SignInUseCase,
    private val registerUseCase: RegisterUseCase,
    private val authRepository: AuthRepository,
) : ViewModel() {

    private val _currentUser = MutableStateFlow<AuthUser?>(null)
    val currentUser: StateFlow<AuthUser?> = _currentUser.asStateFlow()

    // true until the first Firebase auth-state emission is received
    private val _isLoading = MutableStateFlow(true)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            authRepository.observeCurrentUser().collect { user ->
                _currentUser.value = user
                _isLoading.value = false
            }
        }
    }

    fun signIn(email: String, password: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null, fieldError = emptyMap()) }
            signInUseCase(email, password)
                .onSuccess { _uiState.update { it.copy(isLoading = false) } }
                .onFailure { err -> _uiState.update { it.copy(isLoading = false, errorMessage = err.friendlyMessage(), fieldError = err.fieldErrors()) } }
        }
    }

    fun register(email: String, password: String, displayName: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null, fieldError = emptyMap()) }
            registerUseCase(email, password, displayName)
                .onSuccess { _uiState.update { it.copy(isLoading = false) } }
                .onFailure { err -> _uiState.update { it.copy(isLoading = false, errorMessage = err.friendlyMessage(), fieldError = err.fieldErrors()) } }
        }
    }

    fun sendPasswordReset(email: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            authRepository.sendPasswordReset(email)
                .onSuccess { _uiState.update { it.copy(isLoading = false) } }
                .onFailure { err -> _uiState.update { it.copy(isLoading = false, errorMessage = err.friendlyMessage()) } }
        }
    }

    fun setRole(role: UserRole) {
        viewModelScope.launch {
            val uid = authRepository.observeCurrentUser().first()?.uid ?: return@launch
            _uiState.update { it.copy(isLoading = true) }
            authRepository.setUserRole(uid, role)
                .onSuccess { _uiState.update { it.copy(isLoading = false) } }
                .onFailure { err -> _uiState.update { it.copy(isLoading = false, errorMessage = err.friendlyMessage()) } }
        }
    }

    fun markOnboardingComplete() {
        viewModelScope.launch {
            val uid = authRepository.observeCurrentUser().first()?.uid ?: return@launch
            authRepository.markOnboardingComplete(uid)
        }
    }

    fun signOut() {
        viewModelScope.launch { authRepository.signOut() }
    }

    fun clearError() = _uiState.update { it.copy(errorMessage = null, fieldError = emptyMap()) }
}

private fun Throwable.friendlyMessage(): String = when (this) {
    is AppError.ValidationError -> message ?: "Geçersiz giriş"
    is AppError.AuthError -> when (reason) {
        AppError.AuthReason.INVALID_CREDENTIALS -> "E-posta veya şifre hatalı"
        AppError.AuthReason.EMAIL_TAKEN -> "Bu e-posta adresiyle zaten bir hesap var"
        AppError.AuthReason.WEAK_PASSWORD -> "Şifre çok zayıf (en az 6 karakter olmalı)"
        AppError.AuthReason.USER_NOT_FOUND -> "Bu e-posta adresine ait hesap bulunamadı"
        AppError.AuthReason.SESSION_EXPIRED -> "Oturumunuzun süresi doldu, lütfen tekrar giriş yapın"
        AppError.AuthReason.ACCOUNT_DISABLED -> "Bu hesap devre dışı bırakılmış"
    }
    is AppError.NetworkUnavailable -> "İnternet bağlantısı yok"
    else -> "Bir hata oluştu. Lütfen tekrar deneyin."
}

private fun Throwable.fieldErrors(): Map<String, String> = when (this) {
    is AppError.ValidationError -> mapOf(field to (message ?: "Geçersiz"))
    else -> emptyMap()
}
