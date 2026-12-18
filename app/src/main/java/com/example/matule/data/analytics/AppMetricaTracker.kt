package com.example.matule.data.analytics

import android.app.Application
import android.content.Context
import com.example.matule.domain.model.AnalyticsEvent
import com.example.matule.domain.service.AnalyticsTracker
import io.appmetrica.analytics.AppMetrica
import io.appmetrica.analytics.AppMetricaConfig

/**
 * Аналитика через Яндекс AppMetrica. Единственное место приложения, где используется её SDK.
 * При создании объекта SDK инициализируется.
 *
 * @param context контекст приложения.
 * @param apiKey API-ключ приложения из кабинета AppMetrica.
 * @param isDebug true: SDK пишет свои действия в Logcat.
 */
class AppMetricaTracker(
    context: Context,
    apiKey: String,
    isDebug: Boolean
) : AnalyticsTracker {

    init {
        val builder = AppMetricaConfig.newConfigBuilder(apiKey)
        if (isDebug) builder.withLogs()
        AppMetrica.activate(context.applicationContext, builder.build())
        // Автоматический учёт сессий по открытию и закрытию экранов.
        (context.applicationContext as? Application)?.let(AppMetrica::enableActivityAutoTracking)
    }

    override fun track(event: AnalyticsEvent) {
        if (event.params.isEmpty()) {
            AppMetrica.reportEvent(event.name)
        } else {
            AppMetrica.reportEvent(event.name, event.params)
        }
    }
}
