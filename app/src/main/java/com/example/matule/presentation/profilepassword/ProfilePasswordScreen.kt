package com.example.matule.presentation.profilepassword

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.matule.presentation.common.EmojiTitle
import com.example.matule.presentation.common.ErrorSnackBar
import com.example.uikit.components.AppButton
import com.example.uikit.components.AppTextField
import com.example.uikit.ui.textRegular

/**
 * Экран «Создание пароля профиля».
 *
 * @param viewModel ViewModel экрана.
 * @param onRegistered вызывается после успешной регистрации.
 * @param modifier модификатор для внешних настроек.
 */
@Composable
fun ProfilePasswordScreen(
    viewModel: ProfilePasswordViewModel,
    onRegistered: () -> Unit,
    modifier: Modifier = Modifier
) {
    val state by viewModel.state.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            when (event) {
                ProfilePasswordEvent.Registered -> onRegistered()
            }
        }
    }

    ProfilePasswordContent(
        state = state,
        onPasswordChange = viewModel::onPasswordChange,
        onConfirmChange = viewModel::onConfirmChange,
        onSaveClick = viewModel::onSaveClick,
        onErrorDismiss = viewModel::onErrorDismiss,
        modifier = modifier
    )
}

/**
 * Внешний вид экрана «Создание пароля профиля».
 *
 * @param state состояние экрана.
 * @param onPasswordChange вызывается при изменении пароля.
 * @param onConfirmChange вызывается при изменении повтора пароля.
 * @param onSaveClick вызывается при нажатии на «Сохранить».
 * @param onErrorDismiss вызывается, когда уведомление нужно убрать.
 * @param modifier модификатор для внешних настроек.
 */
@Composable
private fun ProfilePasswordContent(
    state: ProfilePasswordUiState,
    onPasswordChange: (String) -> Unit,
    onConfirmChange: (String) -> Unit,
    onSaveClick: () -> Unit,
    onErrorDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier.fillMaxSize().background(Color.White)) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .systemBarsPadding()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
        ) {
            Spacer(modifier = Modifier.height(40.dp))
            EmojiTitle(emoji = "✋", title = "Создание пароля")
            Spacer(modifier = Modifier.height(12.dp))
            Text(text = "Введите новый пароль", style = textRegular, color = Color.Black)

            Spacer(modifier = Modifier.height(48.dp))
            AppTextField(
                value = state.password,
                onValueChange = onPasswordChange,
                label = "Новый Пароль",
                isPassword = true,
                errorText = state.passwordError
            )
            Spacer(modifier = Modifier.height(16.dp))
            AppTextField(
                value = state.confirm,
                onValueChange = onConfirmChange,
                label = "Повторите пароль",
                isPassword = true,
                errorText = state.confirmError
            )

            Spacer(modifier = Modifier.height(24.dp))
            AppButton(
                text = if (state.isLoading) "Сохраняем…" else "Сохранить",
                onClick = onSaveClick,
                enabled = state.canSubmit
            )
            Spacer(modifier = Modifier.height(24.dp))
        }

        ErrorSnackBar(
            message = state.errorMessage,
            onDismiss = onErrorDismiss,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .systemBarsPadding()
        )
    }
}