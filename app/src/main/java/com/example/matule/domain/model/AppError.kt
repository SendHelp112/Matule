package com.example.matule.domain.model

/**
 * Ошибка, которую слой представления может показать пользователю.
 * Не зависит от сетевой библиотеки: ошибки библиотеки преобразуются в эти в слое DATA.
 *
 * @property message Текст для уведомления.
 */
sealed class AppError(open val message: String) {

    /** Нет подключения к интернету. */
    data object NoConnection : AppError("Нет подключения к интернету")

    /** Сервер не ответил вовремя. */
    data object Timeout : AppError("Превышено время ожидания ответа сервера")

    /** Нужно войти заново (токен отсутствует или недействителен). */
    data class Unauthorized(override val message: String) : AppError(message)

    /** Запись не найдена или недоступна. */
    data class NotFound(override val message: String) : AppError(message)

    /**
     * Сервер вернул ошибку.
     *
     * @property code HTTP-код ответа.
     * @property fieldErrors Ошибки по полям: ключ это имя поля.
     */
    data class Server(
        val code: Int,
        override val message: String,
        val fieldErrors: Map<String, String> = emptyMap()
    ) : AppError(message)

    /** Любая другая ошибка. */
    data class Unknown(override val message: String = "Неизвестная ошибка") : AppError(message)
}