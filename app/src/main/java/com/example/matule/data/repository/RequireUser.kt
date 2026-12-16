package com.example.matule.data.repository

import com.example.matule.domain.model.AppError
import com.example.matule.domain.model.AppResult

/**
 * Выполняет [block], только если пользователь авторизован.
 * Иначе возвращает ошибку [AppError.Unauthorized], чтобы экран попросил войти заново.
 *
 * @param userId Идентификатор текущего пользователя; null, если сессии нет.
 * @param block Действие, получающее идентификатор пользователя.
 */
internal inline fun <T> withUser(
    userId: String?,
    block: (String) -> AppResult<T>
): AppResult<T> =
    if (userId.isNullOrBlank()) {
        AppResult.Failure(AppError.Unauthorized("Войдите в аккаунт заново"))
    } else {
        block(userId)
    }