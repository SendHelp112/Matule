package com.example.matule.data.local

import com.example.network.session.TokenProvider

/**
 * Хранилище токена доступа на устройстве. Сетевая библиотека читает отсюда токен
 * при каждом запросе и сохраняет сюда новый после входа.
 *
 * @property preferences Хранилище на устройстве.
 */
class PreferencesTokenProvider(
    private val preferences: AppPreferences
) : TokenProvider {

    override fun getToken(): String? = preferences.getString(PrefKeys.TOKEN)

    override fun saveToken(token: String) = preferences.putString(PrefKeys.TOKEN, token)

    override fun clearToken() = preferences.remove(PrefKeys.TOKEN)
}