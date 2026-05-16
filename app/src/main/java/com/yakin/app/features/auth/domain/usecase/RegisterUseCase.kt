package com.yakin.app.features.auth.domain.usecase

import com.yakin.app.core.errors.AppError
import com.yakin.app.core.errors.AppResult
import com.yakin.app.features.auth.domain.model.AuthUser
import com.yakin.app.features.auth.domain.repository.AuthRepository
import javax.inject.Inject

class RegisterUseCase @Inject constructor(
    private val repository: AuthRepository,
) {
    suspend operator fun invoke(
        email: String,
        password: String,
        displayName: String,
    ): AppResult<AuthUser> {
        if (email.isBlank()) return Result.failure(AppError.ValidationError("email", "E-posta adresi gereklidir"))
        if (password.length < 6) return Result.failure(AppError.ValidationError("password", "Şifre en az 6 karakter olmalıdır"))
        if (displayName.isBlank()) return Result.failure(AppError.ValidationError("displayName", "Ad Soyad gereklidir"))
        return repository.register(email.trim(), password, displayName.trim())
    }
}
