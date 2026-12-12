package com.example.matule.data.repository

import com.example.matule.data.local.AppPreferences
import com.example.matule.data.local.PrefKeys
import com.example.matule.domain.repository.ScreenStateRepository

/**
 * Реализация [ScreenStateRepository] на хранилище устройства.
 *
 * @property preferences Хранилище на устройстве.
 */
class ScreenStateRepositoryImpl(
    private val preferences: AppPreferences
) : ScreenStateRepository {

    override fun getLastScreen(): String? = preferences.getString(PrefKeys.LAST_SCREEN)

    override fun saveLastScreen(screen: String) =
        preferences.putString(PrefKeys.LAST_SCREEN, screen)

    override fun clear() = preferences.remove(PrefKeys.LAST_SCREEN)
}