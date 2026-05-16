package com.yakin.app.core.errors

typealias AppResult<T> = Result<T>

inline fun <T> appResult(block: () -> T): AppResult<T> = runCatching(block)

inline fun <T> AppResult<T>.onAppFailure(action: (AppError) -> Unit): AppResult<T> {
    onFailure { action(it.toAppError()) }
    return this
}

fun <T> AppResult<T>.appErrorOrNull(): AppError? = exceptionOrNull()?.toAppError()
