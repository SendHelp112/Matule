package com.example.matule.domain.service

import com.example.matule.domain.model.AnalyticsEvent

/**
 * Отправка событий аналитики. Интерфейс слоя DOMAIN: какая система аналитики
 * стоит за ним, решает слой DATA.
 */
interface AnalyticsTracker {

    /**
     * Отправляет событие.
     *
     * @param event что произошло.
     */
    fun track(event: AnalyticsEvent)
}
