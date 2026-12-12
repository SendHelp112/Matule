package com.example.matule

import android.app.Application
import com.example.matule.di.AppContainer

/**
 * Класс приложения. Создаёт контейнер зависимостей один раз при запуске.
 */
class MatuleApp : Application() {

    /** Контейнер зависимостей, доступный экранам. */
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}