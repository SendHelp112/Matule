package com.example.matule.domain.model

/**
 * Результат операции слоя DOMAIN: данные или ошибка.
 *
 * @param T Тип данных при успехе.
 */
sealed interface AppResult<out T> {

    /**
     * Успех.
     *
     * @property data Полученные данные.
     */
    data class Success<out T>(val data: T) : AppResult<T>

    /**
     * Ошибка.
     *
     * @property error Причина ошибки.
     */
    data class Failure(val error: AppError) : AppResult<Nothing>
}

/**
 * Выполняет [action] при успехе и возвращает тот же результат.
 *
 * @param action Действие, получающее данные.
 */
inline fun <T> AppResult<T>.onSuccess(action: (T) -> Unit): AppResult<T> {
    if (this is AppResult.Success) action(data)
    return this
}

/**
 * Выполняет [action] при ошибке и возвращает тот же результат.
 *
 * @param action Действие, получающее ошибку.
 */
inline fun <T> AppResult<T>.onFailure(action: (AppError) -> Unit): AppResult<T> {
    if (this is AppResult.Failure) action(error)
    return this
}