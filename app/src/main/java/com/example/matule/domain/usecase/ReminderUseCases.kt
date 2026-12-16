package com.example.matule.domain.usecase

import com.example.matule.domain.model.Project
import com.example.matule.domain.repository.SettingsRepository
import com.example.matule.domain.service.ReminderScheduler

/** Сроки напоминаний. */
object ReminderPolicy {
    /** Через сколько без активности в проекте напомнить о нём: 3 минуты. */
    const val PROJECT_INACTIVITY_MS = 3 * 60_000L

    /** Через сколько после ухода из приложения позвать обратно: 1 минута. */
    const val APP_INACTIVITY_MS = 60_000L
}

/**
 * Фиксирует активность в проекте: перезапускает отсчёт трёх минут до напоминания.
 *
 * @param scheduler планировщик напоминаний.
 * @param settings настройки (напоминания работают, только если включены уведомления).
 */
class TrackProjectActivityUseCase(
    private val scheduler: ReminderScheduler,
    private val settings: SettingsRepository
) {
    /**
     * Запоминает, что пользователь только что работал с проектом.
     *
     * @param project проект, с которым работает пользователь.
     */
    operator fun invoke(project: Project) {
        if (!settings.areNotificationsEnabled()) return
        scheduler.scheduleProjectInactivity(project.title, ReminderPolicy.PROJECT_INACTIVITY_MS)
    }
}

/**
 * Приложение вернулось на передний план: отменяет напоминание «вы давно не заходили».
 *
 * @param scheduler планировщик напоминаний.
 */
class AppForegroundUseCase(private val scheduler: ReminderScheduler) {
    /** Отменяет напоминание о возвращении. */
    operator fun invoke() = scheduler.cancelAppInactivity()
}

/**
 * Приложение ушло в фон: запускает отсчёт минуты до напоминания о возвращении.
 *
 * @param scheduler планировщик напоминаний.
 * @param settings настройки (напоминания работают, только если включены уведомления).
 */
class AppBackgroundUseCase(
    private val scheduler: ReminderScheduler,
    private val settings: SettingsRepository
) {
    /** Ставит напоминание о возвращении. */
    operator fun invoke() {
        if (!settings.areNotificationsEnabled()) return
        scheduler.scheduleAppInactivity(ReminderPolicy.APP_INACTIVITY_MS)
    }
}

/**
 * Отменяет все напоминания (при выходе из аккаунта и при выключении уведомлений).
 *
 * @param scheduler планировщик напоминаний.
 */
class CancelRemindersUseCase(private val scheduler: ReminderScheduler) {
    /** Отменяет оба напоминания. */
    operator fun invoke() {
        scheduler.cancelProjectInactivity()
        scheduler.cancelAppInactivity()
    }
}