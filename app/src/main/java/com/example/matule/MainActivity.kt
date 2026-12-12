package com.example.matule

import android.os.Bundle
import androidx.fragment.app.FragmentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.matule.presentation.navigation.MatuleNavHost
import com.example.uikit.ui.MatuleTheme

/** Единственная Activity приложения: показывает граф навигации в теме UIKit. */
class MainActivity : FragmentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val container = (application as MatuleApp).container
        setContent {
            MatuleTheme {
                MatuleNavHost(container)
            }
        }
    }
}