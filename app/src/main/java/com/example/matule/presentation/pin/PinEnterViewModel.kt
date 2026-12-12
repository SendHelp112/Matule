package com.example.matule.presentation.pin

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.matule.domain.usecase.VerifyPinUseCase
import com.example.matule.domain.validation.PinPolicy
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Пауза после ввода последней цифры, чтобы успела закраситься последняя точка. */
private const val COMPLETE_DELAY_MS = 150L

/**
 * Состояние экрана входа по PIN-коду.
 *
 * @property pin Введённые цифры.
 * @property errorMessage Текст уведомления об ошибке; `null`, если уведомления нет.
 */
data class PinEnterUiState(
    val pin: String = "",
    val errorMessage: String? = null
)

/** Одноразовые события экрана входа по PIN-коду. */
sealed interface PinEnterEvent {
    /** Вход выполнен (по PIN-коду или биометрии): можно переходить дальше. */
    data object Success : PinEnterEvent
}

/**
 * ViewModel экрана входа по PIN-коду.
 *
 * @property verifyPinUseCase Сценарий проверки PIN-кода.
 */
class PinEnterViewModel(
    private val verifyPinUseCase: VerifyPinUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(PinEnterUiState())

    /** Текущее состояние экрана. */
    val state: StateFlow<PinEnterUiState> = _state.asStateFlow()

    private val _events = Channel<PinEnterEvent>(Channel.BUFFERED)

    /** Одноразовые события (например, переход после входа). */
    val events: Flow<PinEnterEvent> = _events.receiveAsFlow()

    /**
     * Нажата цифра. Когда введены все цифры, код проверяется.
     *
     * @param digit Цифра от 0 до 9.
     */
    fun onDigit(digit: Int) {
        if (_state.value.pin.length >= PinPolicy.LENGTH) return
        val pin = _state.value.pin + digit
        _state.update { it.copy(pin = pin) }
        if (pin.length == PinPolicy.LENGTH) {
            viewModelScope.launch {
                delay(COMPLETE_DELAY_MS)
                if (verifyPinUseCase(pin)) {
                    _events.send(PinEnterEvent.Success)
                } else {
                    _state.value = PinEnterUiState(errorMessage = "Неверный PIN-код")
                }
            }
        }
    }

    /** Нажата кнопка «стереть». Пока код проверяется, не работает. */
    fun onBackspace() = _state.update {
        if (it.pin.length >= PinPolicy.LENGTH) it else it.copy(pin = it.pin.dropLast(1))
    }

    /** Биометрия подтверждена: вход выполнен без PIN-кода. */
    fun onBiometricSuccess() {
        _events.trySend(PinEnterEvent.Success)
    }

    /** Пользователь закрыл уведомление (или оно скрылось по таймеру). */
    fun onErrorDismiss() = _state.update { it.copy(errorMessage = null) }
}