package com.example.matule.presentation.pin

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier

/**
 * Экран создания PIN-кода («Создайте пароль»).
 *
 * @param viewModel ViewModel экрана.
 * @param onCreated вызывается, когда PIN-код создан.
 * @param modifier модификатор для внешних настроек.
 */
@Composable
fun PinCreateScreen(
    viewModel: PinCreateViewModel,
    onCreated: () -> Unit,
    modifier: Modifier = Modifier
) {
    val state by viewModel.state.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            when (event) {
                PinCreateEvent.Created -> onCreated()
            }
        }
    }

    PinScreenLayout(
        title = if (state.isConfirmStep) "Повторите пароль" else "Создайте пароль",
        subtitle = "Для защиты ваших персональных данных",
        filled = state.pin.length,
        onDigit = viewModel::onDigit,
        onBackspace = viewModel::onBackspace,
        errorMessage = state.errorMessage,
        onErrorDismiss = viewModel::onErrorDismiss,
        modifier = modifier
    )
}