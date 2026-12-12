package com.example.matule.presentation.login

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.matule.presentation.common.ErrorSnackBar
import com.example.uikit.components.AppButton
import com.example.uikit.components.AppSocialButton
import com.example.uikit.components.AppTextField
import com.example.uikit.components.SocialBrand
import com.example.uikit.ui.accent
import com.example.uikit.ui.captionRegular
import com.example.uikit.ui.description
import com.example.uikit.ui.textRegular
import com.example.uikit.ui.title2ExtraBold

/**
 * Экран «Вход и регистрация».
 *
 * @param viewModel ViewModel экрана.
 * @param onLoggedIn вызывается после успешного входа.
 * @param onRegister вызывается при нажатии на «Зарегистрироваться».
 * @param modifier модификатор для внешних настроек.
 */
@Composable
fun LoginScreen(
    viewModel: LoginViewModel,
    onLoggedIn: () -> Unit,
    onRegister: () -> Unit,
    modifier: Modifier = Modifier
) {
    val state by viewModel.state.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            when (event) {
                LoginEvent.LoggedIn -> onLoggedIn()
            }
        }
    }

    LoginContent(
        state = state,
        onEmailChange = viewModel::onEmailChange,
        onPasswordChange = viewModel::onPasswordChange,
        onLoginClick = viewModel::onLoginClick,
        onRegister = onRegister,
        onSocialClick = viewModel::onSocialClick,
        onErrorDismiss = viewModel::onErrorDismiss,
        modifier = modifier
    )
}

/**
 * Внешний вид экрана входа. Ничего не знает про ViewModel: получает состояние и сообщает о действиях.
 *
 * @param state состояние экрана.
 * @param onEmailChange вызывается при изменении почты.
 * @param onPasswordChange вызывается при изменении пароля.
 * @param onLoginClick вызывается при нажатии на «Далее».
 * @param onRegister вызывается при нажатии на «Зарегистрироваться».
 * @param onSocialClick вызывается при нажатии на кнопку соцсети, получает её название.
 * @param onErrorDismiss вызывается, когда уведомление нужно убрать.
 * @param modifier модификатор для внешних настроек.
 */
@Composable
private fun LoginContent(
    state: LoginUiState,
    onEmailChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onLoginClick: () -> Unit,
    onRegister: () -> Unit,
    onSocialClick: (String) -> Unit,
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

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(text = "✋", fontSize = 28.sp)
                Spacer(modifier = Modifier.width(12.dp))
                Text(text = "Добро пожаловать!", style = title2ExtraBold, color = Color.Black)
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "Войдите, чтобы пользоваться функциями приложения",
                style = textRegular,
                color = Color.Black
            )

            Spacer(modifier = Modifier.height(48.dp))

            AppTextField(
                value = state.email,
                onValueChange = onEmailChange,
                label = "Вход по E-mail",
                placeholderText = "example@mail.com",
                errorText = state.emailError,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email)
            )
            Spacer(modifier = Modifier.height(16.dp))
            AppTextField(
                value = state.password,
                onValueChange = onPasswordChange,
                label = "Пароль",
                isPassword = true
            )

            Spacer(modifier = Modifier.height(24.dp))
            AppButton(
                text = if (state.isLoading) "Входим…" else "Далее",
                onClick = onLoginClick,
                enabled = state.canSubmit
            )

            Text(
                text = "Зарегистрироваться",
                style = textRegular,
                color = accent,
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .padding(top = 16.dp)
                    .clickable(onClick = onRegister)
                    .padding(8.dp)
            )

            Spacer(modifier = Modifier.height(40.dp))
            Text(
                text = "Или войдите с помощью",
                style = captionRegular,
                color = description,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )
            Spacer(modifier = Modifier.height(16.dp))
            AppSocialButton(brand = SocialBrand.VK, onClick = { onSocialClick("VK") })
            Spacer(modifier = Modifier.height(16.dp))
            AppSocialButton(brand = SocialBrand.Yandex, onClick = { onSocialClick("Yandex") })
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