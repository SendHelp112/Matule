package com.example.matule.domain.repository

/** Настройки приложения, хранящиеся на устройстве. */
interface SettingsRepository {

    /** Возвращает `true`, если уведомления включены (по умолчанию включены). */
    fun areNotificationsEnabled(): Boolean

    /**
     * Включает или выключает уведомления.
     *
     * @param enabled `true`, чтобы включить.
     */
    fun setNotificationsEnabled(enabled: Boolean)
}