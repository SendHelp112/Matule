package com.example.matule.domain.repository

import com.example.matule.domain.model.AppResult
import com.example.matule.domain.model.RegistrationData
import com.example.matule.domain.model.UserProfile

/** Вход, регистрация и выход (общение с сервером). */
interface AuthRepository {

    /**
     * Вход по почте и паролю.
     *
     * @param email Электронная почта.
     * @param password Пароль.
     * @return Профиль вошедшего пользователя либо ошибка.
     */
    suspend fun login(email: String, password: String): AppResult<UserProfile>

    /**
     * Регистрация нового пользователя с последующим входом.
     *
     * @param data Данные нового пользователя.
     * @return Профиль вошедшего пользователя либо ошибка.
     */
    suspend fun register(data: RegistrationData): AppResult<UserProfile>

    /** Выход: токен доступа удаляется на устройстве (запрос на сервер не отправляется). */
    fun logout()
}