package com.example.matule.presentation.pin

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.matule.presentation.common.ErrorSnackBar
import com.example.uikit.components.AppNumpad
import com.example.uikit.components.AppPinDots
import com.example.uikit.ui.captionRegular
import com.example.uikit.ui.description
import com.example.uikit.ui.title2ExtraBold

/**
 * Общий вид экранов PIN-кода: заголовок, точки, цифровая клавиатура и уведомление об ошибке.
 *
 * @param title заголовок.
 * @param subtitle пояснение под заголовком; `null`, если пояснения нет.
 * @param filled сколько цифр уже введено (сколько точек закрашено).
 * @param onDigit вызывается при нажатии на цифру.
 * @param onBackspace вызывается при нажатии на кнопку «стереть».
 * @param errorMessage текст уведомления об ошибке; `null`, если уведомления нет.
 * @param onErrorDismiss вызывается, когда уведомление нужно убрать.
 * @param modifier модификатор для внешних настроек.
 */
@Composable
fun PinScreenLayout(
    title: String,
    subtitle: String?,
    filled: Int,
    onDigit: (Int) -> Unit,
    onBackspace: () -> Unit,
    errorMessage: String?,
    onErrorDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier.fillMaxSize().background(Color.White)) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .systemBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(96.dp))
            Text(
                text = title,
                style = title2ExtraBold,
                color = Color.Black,
                textAlign = TextAlign.Center
            )
            if (subtitle != null) {
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = subtitle,
                    style = captionRegular,
                    color = description,
                    textAlign = TextAlign.Center
                )
            }
            Spacer(modifier = Modifier.height(48.dp))
            AppPinDots(filled = filled)
            Spacer(modifier = Modifier.height(48.dp))
            AppNumpad(onDigit = onDigit, onBackspace = onBackspace)
            Spacer(modifier = Modifier.height(24.dp))
        }

        ErrorSnackBar(
            message = errorMessage,
            onDismiss = onErrorDismiss,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .systemBarsPadding()
        )
    }
}