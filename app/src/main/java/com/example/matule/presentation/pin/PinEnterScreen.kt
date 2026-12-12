package com.example.matule.presentation.pin

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import com.example.matule.presentation.common.BiometricHelper

/**
 * Экран входа по PIN-коду или биометрии («Вход»). При открытии сразу предлагает биометрию,
 * если она доступна; её можно закрыть и ввести PIN-код.
 *
 * @param viewModel ViewModel экрана.
 * @param biometric помощник для входа по биометрии.
 * @param onSuccess вызывается после успешного входа.
 * @param modifier модификатор для внешних настроек.
 */
@Composable
fun PinEnterScreen(
    viewModel: PinEnterViewModel,
    biometric: BiometricHelper,
    onSuccess: () -> Unit,
    modifier: Modifier = Modifier
) {
    val state by viewModel.state.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            when (event) {
                PinEnterEvent.Success -> onSuccess()
            }
        }
    }

    LaunchedEffect(Unit) {
        if (biometric.isAvailable()) {
            biometric.authenticate(
                title = "Вход в Matule",
                subtitle = "Подтвердите вход отпечатком пальца",
                negativeText = "Ввести PIN-код",
                onSuccess = viewModel::onBiometricSuccess
            )
        }
    }

    PinScreenLayout(
        title = "Вход",
        subtitle = null,
        filled = state.pin.length,
        onDigit = viewModel::onDigit,
        onBackspace = viewModel::onBackspace,
        errorMessage = state.errorMessage,
        onErrorDismiss = viewModel::onErrorDismiss,
        modifier = modifier
    )
}