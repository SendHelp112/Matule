package com.example.matule.data.repository

import com.example.matule.data.local.AppPreferences
import com.example.matule.data.local.PrefKeys
import com.example.matule.domain.repository.SettingsRepository

/**
 * Реализация [SettingsRepository] на хранилище устройства.
 *
 * @property preferences Хранилище на устройстве.
 */
class SettingsRepositoryImpl(
    private val preferences: AppPreferences
) : SettingsRepository {

    override fun areNotificationsEnabled(): Boolean =
        preferences.getString(PrefKeys.NOTIFICATIONS) != DISABLED

    override fun setNotificationsEnabled(enabled: Boolean) =
        preferences.putString(PrefKeys.NOTIFICATIONS, if (enabled) ENABLED else DISABLED)

    private companion object {
        const val ENABLED = "1"
        const val DISABLED = "0"
    }
}