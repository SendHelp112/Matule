package com.example.matule.presentation.splash

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.sp
import com.example.uikit.ui.textRegular
import kotlinx.coroutines.delay

/** Сколько миллисекунд показывается заставка. */
private const val SPLASH_DURATION_MS = 1_500L

/**
 * Заставка: синий градиент и название приложения. Через 1,5 секунды вызывает [onFinished].
 *
 * @param onFinished вызывается, когда заставку нужно сменить следующим экраном.
 * @param modifier модификатор для внешних настроек.
 */
@Composable
fun SplashScreen(
    onFinished: () -> Unit,
    modifier: Modifier = Modifier
) {
    LaunchedEffect(Unit) {
        delay(SPLASH_DURATION_MS)
        onFinished()
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF4F93DC), Color(0xFF1B53F1), Color(0xFF63A9DF))
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "Matule",
            color = Color.White,
            style = textRegular.copy(fontSize = 34.sp)
        )
    }
}