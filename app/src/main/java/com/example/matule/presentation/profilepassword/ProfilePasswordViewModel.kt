package com.example.matule.presentation.profilepassword

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.matule.domain.model.AppError
import com.example.matule.domain.model.AppResult
import com.example.matule.domain.repository.RegistrationDraftRepository
import com.example.matule.domain.usecase.RegisterUseCase
import com.example.matule.domain.validation.PasswordProblem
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
 * Состояние экрана «Создание пароля профиля».
 *
 * @property password Новый пароль.
 * @property confirm Повтор пароля.
 * @property passwordError Ошибка под полем пароля; `null`, если ошибки нет.
 * @property confirmError Ошибка под полем повтора; `null`, если ошибки нет.
 * @property isLoading `true`, пока выполняется регистрация.
 * @property errorMessage Текст уведомления об ошибке; `null`, если уведомления нет.
 */
data class ProfilePasswordUiState(
    val password: String = "",
    val confirm: String = "",
    val passwordError: String? = null,
    val confirmError: String? = null,
    val isLoading: Boolean = false,
    val errorMessage: String? = null
) {
    /** Кнопка «Сохранить» активна, когда оба поля заполнены и запрос не выполняется. */
    val canSubmit: Boolean get() = password.isNotEmpty() && confirm.isNotEmpty() && !isLoading
}

/** Одноразовые события экрана «Создание пароля профиля». */
sealed interface ProfilePasswordEvent {
    /** Регистрация прошла успешно: можно переходить дальше. */
    data object Registered : ProfilePasswordEvent
}

/**
 * ViewModel экрана «Создание пароля профиля»: проверяет пароль и регистрирует пользователя.
 *
 * @property draftRepository Хранилище черновика (данные с предыдущего экрана).
 * @property registerUseCase Сценарий регистрации.
 */
class ProfilePasswordViewModel(
    private val draftRepository: RegistrationDraftRepository,
    private val registerUseCase: RegisterUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(ProfilePasswordUiState())

    /** Текущее состояние экрана. */
    val state: StateFlow<ProfilePasswordUiState> = _state.asStateFlow()

    private val _events = Channel<ProfilePasswordEvent>(Channel.BUFFERED)

    /** Одноразовые события (например, переход после регистрации). */
    val events: Flow<ProfilePasswordEvent> = _events.receiveAsFlow()

    /** @param value Новый пароль. Ошибка под полем сбрасывается. */
    fun onPasswordChange(value: String) =
        _state.update { it.copy(password = value, passwordError = null) }

    /** @param value Новый повтор пароля. Ошибка под полем сбрасывается. */
    fun onConfirmChange(value: String) =
        _state.update { it.copy(confirm = value, confirmError = null) }

    /** Пользователь закрыл уведомление (или оно скрылось по таймеру). */
    fun onErrorDismiss() = _state.update { it.copy(errorMessage = null) }

    /** Нажата кнопка «Сохранить»: проверяет пароль и выполняет регистрацию. */
    fun onSaveClick() {
        val current = _state.value

        val problems = Validators.passwordProblems(current.password)
        if (problems.isNotEmpty()) {
            _state.update { it.copy(passwordError = problems.toMessage()) }
            return
        }
        if (current.password != current.confirm) {
            _state.update { it.copy(confirmError = "Пароли не совпадают") }
            return
        }

        val data = draftRepository.get().toRegistrationData(current.password)
        if (data == null) {
            _state.update { it.copy(errorMessage = "Вернитесь назад и заполните все данные профиля") }
            return
        }

        _state.update { it.copy(isLoading = true) }
        viewModelScope.launch {
            when (val result = registerUseCase(data)) {
                is AppResult.Success -> {
                    draftRepository.clear()
                    _state.update { it.copy(isLoading = false) }
                    _events.send(ProfilePasswordEvent.Registered)
                }
                is AppResult.Failure -> _state.update {
                    it.copy(isLoading = false, errorMessage = result.error.toRegistrationMessage())
                }
            }
        }
    }
}

/** Собирает текст ошибки пароля: «Нужно: не менее 8 символов, цифра». */
private fun List<PasswordProblem>.toMessage(): String =
    "Нужно: " + joinToString(", ") {
        when (it) {
            PasswordProblem.TOO_SHORT -> "не менее ${Validators.MIN_PASSWORD_LENGTH} символов"
            PasswordProblem.NO_UPPERCASE -> "заглавная буква"
            PasswordProblem.NO_LOWERCASE -> "строчная буква"
            PasswordProblem.NO_DIGIT -> "цифра"
            PasswordProblem.NO_SPECIAL -> "специальный символ"
        }
    }

/** Ошибка сервера по полю `email` означает, что почта занята или некорректна. */
private fun AppError.toRegistrationMessage(): String =
    if (this is AppError.Server && fieldErrors.containsKey("email")) {
        "Такая почта уже зарегистрирована или указана неверно. Вернитесь назад и измените её"
    } else {
        toUserMessage()
    }