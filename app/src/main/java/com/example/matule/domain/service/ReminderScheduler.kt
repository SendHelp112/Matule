package com.example.matule.domain.service

/**
 * Планировщик напоминаний. Интерфейс слоя DOMAIN: как именно напоминания
 * ставятся и показываются, решает слой DATA.
 */
interface ReminderScheduler {

    /**
     * Ставит напоминание «вы давно не работали над проектом». Повторный вызов заменяет прежнее.
     *
     * @param projectTitle название проекта для текста уведомления.
     * @param delayMs через сколько миллисекунд показать уведомление.
     */
    fun scheduleProjectInactivity(projectTitle: String, delayMs: Long)

    /** Отменяет напоминание о проекте. */
    fun cancelProjectInactivity()

    /**
     * Ставит напоминание «вы давно не заходили в приложение». Повторный вызов заменяет прежнее.
     *
     * @param delayMs через сколько миллисекунд показать уведомление.
     */
    fun scheduleAppInactivity(delayMs: Long)

    /** Отменяет напоминание о возвращении в приложение. */
    fun cancelAppInactivity()
}