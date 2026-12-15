package com.example.matule.presentation.cart

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.matule.domain.model.AppError
import com.example.matule.domain.model.CartItem
import com.example.matule.domain.model.onFailure
import com.example.matule.domain.model.onSuccess
import com.example.matule.domain.model.totalSum
import com.example.matule.domain.usecase.ChangeCartCountUseCase
import com.example.matule.domain.usecase.ClearCartUseCase
import com.example.matule.domain.usecase.GetCartUseCase
import com.example.matule.domain.usecase.PlaceOrderUseCase
import com.example.matule.domain.usecase.RemoveFromCartUseCase
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/**
 * Состояние экрана «Корзина».
 *
 * @param items позиции корзины.
 * @param isLoading true, пока корзина загружается впервые.
 * @param isBusy true, пока идёт очистка или оформление заказа.
 * @param orderPlaced true, когда заказ оформлен: экран показывает уведомление и затем уходит на Главную.
 */
data class CartUiState(
    val items: List<CartItem> = emptyList(),
    val isLoading: Boolean = true,
    val isBusy: Boolean = false,
    val orderPlaced: Boolean = false
) {
    /** Итоговая сумма корзины. */
    val total: Double get() = items.totalSum()
}

/** Одноразовые события экрана «Корзина». */
sealed interface CartEvent {
    /**
     * Нужно показать уведомление об ошибке.
     *
     * @param error ошибка, которую показать пользователю.
     */
    data class ShowError(val error: AppError) : CartEvent
}

/**
 * Логика экрана «Корзина»: загрузка, изменение количества, удаление позиции,
 * очистка и оформление заказа.
 *
 * Изменения сразу отражаются на экране, а на сервер уходят по очереди (через [Mutex]),
 * чтобы быстрые нажатия не перемешались. Если сервер отказал, корзина перечитывается.
 *
 * @param getCart сценарий получения корзины.
 * @param changeCartCount сценарий изменения количества.
 * @param removeFromCart сценарий удаления позиции.
 * @param clearCart сценарий очистки корзины.
 * @param placeOrder сценарий оформления заказа.
 */
class CartViewModel(
    private val getCart: GetCartUseCase,
    private val changeCartCount: ChangeCartCountUseCase,
    private val removeFromCart: RemoveFromCartUseCase,
    private val clearCart: ClearCartUseCase,
    private val placeOrder: PlaceOrderUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(CartUiState())

    /** Текущее состояние экрана. */
    val state: StateFlow<CartUiState> = _state.asStateFlow()

    private val _events = Channel<CartEvent>(Channel.BUFFERED)

    /** Одноразовые события (ошибки). */
    val events: Flow<CartEvent> = _events.receiveAsFlow()

    /** Очередь запросов на изменение корзины. */
    private val mutex = Mutex()

    init {
        viewModelScope.launch { fetchCart() }
    }

    /**
     * Увеличивает количество в позиции на один.
     *
     * @param itemId идентификатор позиции корзины.
     */
    fun onIncrement(itemId: String) {
        val item = _state.value.items.firstOrNull { it.id == itemId } ?: return
        changeCount(itemId, item.count + 1)
    }

    /**
     * Уменьшает количество в позиции на один (не меньше одного).
     *
     * @param itemId идентификатор позиции корзины.
     */
    fun onDecrement(itemId: String) {
        val item = _state.value.items.firstOrNull { it.id == itemId } ?: return
        changeCount(itemId, item.count - 1)
    }

    /**
     * Удаляет позицию из корзины (крестик на карточке).
     *
     * @param itemId идентификатор позиции корзины.
     */
    fun onRemove(itemId: String) {
        _state.update { s -> s.copy(items = s.items.filterNot { it.id == itemId }) }
        viewModelScope.launch {
            mutex.withLock { removeFromCart(itemId) }
                .onFailure { error ->
                    _events.send(CartEvent.ShowError(error))
                    fetchCart()
                }
        }
    }

    /** Очищает корзину целиком (иконка в хэдере). */
    fun onClear() {
        val items = _state.value.items
        if (items.isEmpty() || _state.value.isBusy) return
        viewModelScope.launch {
            _state.update { it.copy(isBusy = true) }
            mutex.withLock { clearCart(items) }
                .onSuccess { _state.update { s -> s.copy(items = emptyList()) } }
                .onFailure { error ->
                    _events.send(CartEvent.ShowError(error))
                    fetchCart()
                }
            _state.update { it.copy(isBusy = false) }
        }
    }

    /** Оформляет заказ из текущих позиций (кнопка «Перейти к оформлению заказа»). */
    fun onCheckout() {
        val snapshot = _state.value
        if (snapshot.items.isEmpty() || snapshot.isBusy || snapshot.orderPlaced) return
        viewModelScope.launch {
            _state.update { it.copy(isBusy = true) }
            mutex.withLock { placeOrder(_state.value.items) }
                .onSuccess {
                    _state.update { s -> s.copy(items = emptyList(), orderPlaced = true) }
                }
                .onFailure { error -> _events.send(CartEvent.ShowError(error)) }
            _state.update { it.copy(isBusy = false) }
        }
    }

    /**
     * Меняет количество на экране и отправляет новое значение на сервер.
     *
     * @param itemId идентификатор позиции корзины.
     * @param count новое количество; значения меньше 1 игнорируются.
     */
    private fun changeCount(itemId: String, count: Int) {
        if (count < 1) return
        _state.update { s ->
            s.copy(items = s.items.map { if (it.id == itemId) it.copy(count = count) else it })
        }
        viewModelScope.launch {
            mutex.withLock { changeCartCount(itemId, count) }
                .onFailure { error ->
                    _events.send(CartEvent.ShowError(error))
                    fetchCart()
                }
        }
    }

    /** Загружает корзину с сервера и показывает ошибку, если не получилось. */
    private suspend fun fetchCart() {
        getCart()
            .onSuccess { list -> _state.update { it.copy(items = list) } }
            .onFailure { error -> _events.send(CartEvent.ShowError(error)) }
        _state.update { it.copy(isLoading = false) }
    }
}