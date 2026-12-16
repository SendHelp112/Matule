package com.example.matule

import android.app.Application
import com.example.matule.data.notification.NotificationHelper
import com.example.matule.di.AppContainer

/**
 * Класс приложения. Создаёт контейнер зависимостей и канал уведомлений один раз при запуске.
 */
class MatuleApp : Application() {

    /** Контейнер зависимостей, доступный экранам. */
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
        NotificationHelper.createChannel(this)
    }
}