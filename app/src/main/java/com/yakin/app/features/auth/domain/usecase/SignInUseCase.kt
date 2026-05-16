package com.yakin.app.features.auth.domain.usecase

import com.yakin.app.core.errors.AppError
import com.yakin.app.core.errors.AppResult
import com.yakin.app.features.auth.domain.model.AuthUser
import com.yakin.app.features.auth.domain.repository.AuthRepository
import javax.inject.Inject

class SignInUseCase @Inject constructor(
    private val repository: AuthRepository,
) {
    suspend operator fun invoke(email: String, password: String): AppResult<AuthUser> {
        if (email.isBlank()) return Result.failure(AppError.ValidationError("email", "Email is required"))
        if (password.isBlank()) return Result.failure(AppError.ValidationError("password", "Password is required"))
        return repository.signIn(email.trim(), password)
    }
}
