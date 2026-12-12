package com.example.matule.data.repository

import com.example.matule.data.local.AppPreferences
import com.example.matule.data.local.PrefKeys
import com.example.matule.domain.repository.SessionRepository
import com.example.network.session.TokenProvider

/**
 * Реализация [SessionRepository] на хранилище устройства.
 *
 * @property preferences Хранилище на устройстве.
 * @property tokenProvider Хранилище токена (пользователь авторизован, пока токен есть).
 */
class SessionRepositoryImpl(
    private val preferences: AppPreferences,
    private val tokenProvider: TokenProvider
) : SessionRepository {

    override fun isLoggedIn(): Boolean = !tokenProvider.getToken().isNullOrEmpty()

    override fun getUserId(): String? = preferences.getString(PrefKeys.USER_ID)

    override fun saveUserId(userId: String) = preferences.putString(PrefKeys.USER_ID, userId)

    override fun clear() = preferences.remove(PrefKeys.USER_ID)
}