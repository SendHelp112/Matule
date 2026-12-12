package com.example.matule.domain.repository

/** Данные сессии, сохранённые на устройстве. */
interface SessionRepository {

    /** Возвращает `true`, если пользователь авторизован (на устройстве есть токен). */
    fun isLoggedIn(): Boolean

    /** Возвращает идентификатор вошедшего пользователя или `null`. */
    fun getUserId(): String?

    /**
     * Сохраняет идентификатор вошедшего пользователя.
     *
     * @param userId Идентификатор пользователя.
     */
    fun saveUserId(userId: String)

    /** Удаляет данные сессии. */
    fun clear()
}