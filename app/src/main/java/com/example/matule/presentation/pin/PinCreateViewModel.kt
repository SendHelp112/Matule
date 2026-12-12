package com.example.matule.presentation.pin

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.matule.domain.usecase.CreatePinUseCase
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
 * Состояние экрана создания PIN-кода.
 *
 * @property pin Цифры, введённые на текущем шаге.
 * @property firstPin PIN-код, введённый на первом шаге; `null`, если идёт первый шаг.
 * @property errorMessage Текст уведомления об ошибке; `null`, если уведомления нет.
 */
data class PinCreateUiState(
    val pin: String = "",
    val firstPin: String? = null,
    val errorMessage: String? = null
) {
    /** `true`, если пользователь повторяет PIN-код (второй шаг). */
    val isConfirmStep: Boolean get() = firstPin != null
}

/** Одноразовые события экрана создания PIN-кода. */
sealed interface PinCreateEvent {
    /** PIN-код создан и сохранён: можно переходить дальше. */
    data object Created : PinCreateEvent
}

/**
 * ViewModel экрана создания PIN-кода: сначала ввод, затем повтор для подтверждения.
 *
 * @property createPinUseCase Сценарий сохранения PIN-кода.
 */
class PinCreateViewModel(
    private val createPinUseCase: CreatePinUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(PinCreateUiState())

    /** Текущее состояние экрана. */
    val state: StateFlow<PinCreateUiState> = _state.asStateFlow()

    private val _events = Channel<PinCreateEvent>(Channel.BUFFERED)

    /** Одноразовые события (например, переход после создания PIN-кода). */
    val events: Flow<PinCreateEvent> = _events.receiveAsFlow()

    /**
     * Нажата цифра. Когда введены все цифры, код обрабатывается.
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
                onPinComplete(pin)
            }
        }
    }

    /** Нажата кнопка «стереть». Пока код обрабатывается, не работает. */
    fun onBackspace() = _state.update {
        if (it.pin.length >= PinPolicy.LENGTH) it else it.copy(pin = it.pin.dropLast(1))
    }

    /** Пользователь закрыл уведомление (или оно скрылось по таймеру). */
    fun onErrorDismiss() = _state.update { it.copy(errorMessage = null) }

    /** Обрабатывает полностью введённый код: запоминает его, сверяет повтор или сообщает об ошибке. */
    private suspend fun onPinComplete(pin: String) {
        val first = _state.value.firstPin
        when {
            first == null -> _state.update { it.copy(pin = "", firstPin = pin) }
            first == pin -> {
                createPinUseCase(pin)
                _events.send(PinCreateEvent.Created)
            }
            else -> _state.value = PinCreateUiState(
                errorMessage = "PIN-коды не совпадают. Попробуйте ещё раз"
            )
        }
    }
}