package com.example.matule.presentation.common

import com.example.matule.domain.model.AppError

/**
 * Текст ошибки для уведомления. Ошибки сети и сервера выводятся с понятным текстом.
 * Серверные сообщения PocketBase приходят по-английски, поэтому к ним добавляется код ответа.
 */
fun AppError.toUserMessage(): String = when (this) {
    is AppError.Server -> "Ошибка сервера ($code): $message"
    else -> message
}