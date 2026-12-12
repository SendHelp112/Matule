package com.example.matule.domain.repository

import com.example.matule.domain.model.AppResult
import com.example.matule.domain.model.UserProfile

/** Получение данных профиля с сервера. */
interface ProfileRepository {

    /**
     * Загружает профиль пользователя.
     *
     * @param userId Идентификатор пользователя.
     * @return Профиль либо ошибка.
     */
    suspend fun getProfile(userId: String): AppResult<UserProfile>
}