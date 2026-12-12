package com.example.matule.presentation.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.matule.domain.model.AppError
import com.example.matule.domain.model.AppResult
import com.example.matule.domain.usecase.LoginUseCase
import com.example.matule.domain.validation.Validators
import com.example.matule.presentation.common.toUserMessage
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * Состояние экрана входа.
 *
 * @property email Введённая почта.
 * @property password Введённый пароль.
 * @property emailError Текст ошибки под полем почты; `null`, если ошибки нет.
 * @property isLoading `true`, пока выполняется запрос на сервер.
 * @property errorMessage Текст уведомления об ошибке; `null`, если уведомления нет.
 */
data class LoginUiState(
    val email: String = "",
    val password: String = "",
    val emailError: String? = null,
    val isLoading: Boolean = false,
    val errorMessage: String? = null
) {
    /** Кнопка «Далее» активна, когда оба поля заполнены и запрос не выполняется. */
    val canSubmit: Boolean get() = email.isNotBlank() && password.isNotEmpty() && !isLoading
}

/** Одноразовые события экрана входа. */
sealed interface LoginEvent {
    /** Вход выполнен: можно переходить дальше. */
    data object LoggedIn : LoginEvent
}

/**
 * ViewModel экрана входа: проверяет почту, выполняет вход и сообщает результат экрану.
 *
 * @property loginUseCase Сценарий входа.
 */
class LoginViewModel(
    private val loginUseCase: LoginUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(LoginUiState())

    /** Текущее состояние экрана. */
    val state: StateFlow<LoginUiState> = _state.asStateFlow()

    private val _events = Channel<LoginEvent>(Channel.BUFFERED)

    /** Одноразовые события (например, переход после входа). */
    val events: Flow<LoginEvent> = _events.receiveAsFlow()

    /**
     * Пользователь изменил почту. Ошибка под полем сбрасывается.
     *
     * @param value Новый текст.
     */
    fun onEmailChange(value: String) = _state.update { it.copy(email = value, emailError = null) }

    /**
     * Пользователь изменил пароль.
     *
     * @param value Новый текст.
     */
    fun onPasswordChange(value: String) = _state.update { it.copy(password = value) }

    /** Пользователь закрыл уведомление (или оно скрылось по таймеру). */
    fun onErrorDismiss() = _state.update { it.copy(errorMessage = null) }

    /**
     * Нажата кнопка входа через соцсеть. Вход через соцсети в задании не реализуется,
     * поэтому показывается уведомление.
     *
     * @param serviceName Название сервиса.
     */
    fun onSocialClick(serviceName: String) =
        _state.update { it.copy(errorMessage = "Вход через $serviceName пока недоступен") }

    /** Нажата кнопка «Далее»: проверяет почту и выполняет вход. */
    fun onLoginClick() {
        val current = _state.value
        val email = current.email.trim()

        if (!Validators.isEmailValid(email)) {
            _state.update { it.copy(emailError = "Введите почту в формате name@domenname.ru") }
            return
        }

        _state.update { it.copy(isLoading = true) }
        viewModelScope.launch {
            when (val result = loginUseCase(email, current.password)) {
                is AppResult.Success -> {
                    _state.update { it.copy(isLoading = false) }
                    _events.send(LoginEvent.LoggedIn)
                }
                is AppResult.Failure -> _state.update {
                    it.copy(isLoading = false, errorMessage = result.error.toLoginMessage())
                }
            }
        }
    }
}

/** Для входа ответ сервера 400 означает неверную почту или пароль. */
private fun AppError.toLoginMessage(): String =
    if (this is AppError.Server && code == 400) "Неверная почта или пароль" else toUserMessage()