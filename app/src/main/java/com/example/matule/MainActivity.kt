package com.example.matule

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.fragment.app.FragmentActivity
import com.example.matule.presentation.navigation.MatuleNavHost
import com.example.uikit.ui.MatuleTheme

/** Единственная Activity приложения: показывает граф навигации в теме UIKit. */
class MainActivity : FragmentActivity() {

    private val container get() = (application as MatuleApp).container

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MatuleTheme {
                MatuleNavHost(container)
            }
        }
    }

    /** Приложение на экране: напоминание «вы давно не заходили» больше не нужно. */
    override fun onStart() {
        super.onStart()
        container.appForegroundUseCase()
    }

    /** Приложение ушло с экрана: запускаем отсчёт минуты до напоминания о возвращении. */
    override fun onStop() {
        super.onStop()
        container.appBackgroundUseCase()
    }
}