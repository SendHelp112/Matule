package com.example.matule.data.analytics

import android.util.Log
import com.example.matule.domain.model.AnalyticsEvent
import com.example.matule.domain.service.AnalyticsTracker

/** Метка сообщений в Logcat. */
private const val TAG = "Analytics"

/**
 * Запасная аналитика без внешнего сервиса: пишет события в Logcat.
 * Используется, когда ключ AppMetrica не задан (например, проект собирают на другом компьютере).
 */
class LogcatAnalyticsTracker : AnalyticsTracker {

    override fun track(event: AnalyticsEvent) {
        Log.d(TAG, "${event.name} ${event.params}")
    }
}
