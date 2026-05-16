package com.yakin.app.core.errors

sealed class AppError : Throwable() {

    // Network / remote
    data class NetworkUnavailable(override val message: String = "No internet connection") : AppError()
    data class TimeoutError(override val message: String = "Request timed out") : AppError()
    data class ServerError(val code: Int, override val message: String) : AppError()
    data class AuthError(val reason: AuthReason, override val message: String) : AppError()
    data class FirestoreError(override val message: String, override val cause: Throwable? = null) : AppError()

    // Local / validation
    data class ValidationError(val field: String, override val message: String) : AppError()
    data class DatabaseError(override val message: String, override val cause: Throwable? = null) : AppError()
    data class NotFoundError(val entityType: String, val id: String) : AppError() {
        override val message = "$entityType with id=$id not found"
    }

    // Business logic
    data class PairingError(val reason: PairingReason, override val message: String) : AppError()
    data class PermissionDenied(val permission: String) : AppError() {
        override val message = "Permission denied: $permission"
    }
    data object SosAlreadyActive : AppError() {
        override val message = "An SOS event is already active"
    }
    data class MedicationScheduleConflict(override val message: String) : AppError()

    // Sync
    data class SyncError(override val message: String, val retryable: Boolean = true) : AppError()
    data class MaxRetriesExceeded(val entityType: String) : AppError() {
        override val message = "Max sync retries exceeded for $entityType"
    }

    // Unknown fallback
    data class UnknownError(override val message: String = "An unexpected error occurred", override val cause: Throwable? = null) : AppError()

    enum class AuthReason {
        INVALID_CREDENTIALS, USER_NOT_FOUND, EMAIL_TAKEN, WEAK_PASSWORD, SESSION_EXPIRED, ACCOUNT_DISABLED
    }

    enum class PairingReason {
        CODE_EXPIRED, CODE_INVALID, ALREADY_PAIRED, PAIR_NOT_FOUND, MAX_PAIRS_REACHED
    }
}

fun Throwable.toAppError(): AppError = when (this) {
    is AppError -> this
    is java.net.UnknownHostException,
    is java.net.ConnectException -> AppError.NetworkUnavailable()
    is java.net.SocketTimeoutException -> AppError.TimeoutError()
    else -> AppError.UnknownError(message ?: "Unknown error", this)
}
