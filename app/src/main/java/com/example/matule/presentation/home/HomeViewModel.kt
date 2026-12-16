package com.example.matule.presentation.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.matule.domain.model.AppError
import com.example.matule.domain.model.CartItem
import com.example.matule.domain.model.Product
import com.example.matule.domain.model.ProductCategory
import com.example.matule.domain.model.Promotion
import com.example.matule.domain.model.onFailure
import com.example.matule.domain.model.onSuccess
import com.example.matule.domain.usecase.GetCartUseCase
import com.example.matule.domain.usecase.GetProductsUseCase
import com.example.matule.domain.usecase.GetPromotionsUseCase
import com.example.matule.domain.usecase.ToggleCartItemUseCase
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import com.example.matule.domain.usecase.GetHomeCacheUseCase

/**
 * Состояние экрана «Главная».
 *
 * @param promotions акции для ленты «Акции и новости».
 * @param products товары выбранной категории.
 * @param category выбранная категория (чип).
 * @param cart текущая корзина: по ней кнопки на карточках знают, что уже добавлено.
 * @param isLoading true, пока идёт первая загрузка или обновление.
 * @param isCartBusy true, пока выполняется добавление или удаление (защита от двойного нажатия).
 * @param selectedProduct товар, для которого открыта шторка описания; null, если шторка закрыта.
 */
data class HomeUiState(
    val promotions: List<Promotion> = emptyList(),
    val products: List<Product> = emptyList(),
    val category: ProductCategory = ProductCategory.All,
    val cart: List<CartItem> = emptyList(),
    val isLoading: Boolean = false,
    val isCartBusy: Boolean = false,
    val selectedProduct: Product? = null
) {
    /** Лежит ли товар [productId] в корзине. */
    fun isInCart(productId: String): Boolean = cart.any { it.product.id == productId }
}

/** Одноразовые события экрана «Главная». */
sealed interface HomeEvent {
    /**
     * Нужно показать уведомление об ошибке.
     *
     * @param error ошибка, которую показать пользователю.
     */
    data class ShowError(val error: AppError) : HomeEvent
}

/**
 * Логика экрана «Главная»: загрузка акций, товаров и корзины, фильтр по категории,
 * шторка описания и кнопка «Добавить / Убрать».
 *
 * @param getPromotions сценарий получения акций.
 * @param getProducts сценарий получения товаров.
 * @param getCart сценарий получения корзины.
 * @param toggleCartItem сценарий «добавить или убрать».
 * @param getHomeCache сценарий получения сохранённого содержимого Главной.
 */
class HomeViewModel(
    private val getPromotions: GetPromotionsUseCase,
    private val getProducts: GetProductsUseCase,
    private val getCart: GetCartUseCase,
    private val toggleCartItem: ToggleCartItemUseCase,
    private val getHomeCache: GetHomeCacheUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(HomeUiState())

    /** Текущее состояние экрана. */
    val state: StateFlow<HomeUiState> = _state.asStateFlow()

    private val _events = Channel<HomeEvent>(Channel.BUFFERED)

    /** Одноразовые события (ошибки). */
    val events: Flow<HomeEvent> = _events.receiveAsFlow()

    private var productsJob: Job? = null

    init {
        // Сначала показываем сохранённое, потом обновляем с сервера.
        val cached = getHomeCache()
        _state.update { it.copy(promotions = cached.promotions, products = cached.products) }
        refresh()
    }

    /** Загружает акции, товары и корзину одновременно. Показывает не больше одной ошибки. */
    fun refresh() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true) }
            var firstError: AppError? = null
            coroutineScope {
                val promotions = async { getPromotions() }
                val products = async { getProducts(_state.value.category) }
                val cart = async { getCart() }

                promotions.await()
                    .onSuccess { list -> _state.update { it.copy(promotions = list) } }
                    .onFailure { error -> firstError = firstError ?: error }
                products.await()
                    .onSuccess { list -> _state.update { it.copy(products = list) } }
                    .onFailure { error -> firstError = firstError ?: error }
                cart.await()
                    .onSuccess { list -> _state.update { it.copy(cart = list) } }
                    .onFailure { error -> firstError = firstError ?: error }
            }
            _state.update { it.copy(isLoading = false) }
            firstError?.let { _events.send(HomeEvent.ShowError(it)) }
        }
    }

    /**
     * Выбор категории: перезагружает только список товаров.
     *
     * @param category выбранная категория.
     */
    fun onCategoryChange(category: ProductCategory) {
        val previous = _state.value.category
        if (category == previous) return
        _state.update { it.copy(category = category) }
        productsJob?.cancel()
        productsJob = viewModelScope.launch {
            getProducts(category)
                .onSuccess { list -> _state.update { it.copy(products = list) } }
                .onFailure { error ->
                    _state.update { it.copy(category = previous) }
                    _events.send(HomeEvent.ShowError(error))
                }
        }
    }

    /**
     * Нажатие на карточку: открывает шторку с описанием.
     *
     * @param product товар, на который нажали.
     */
    fun onProductClick(product: Product) {
        _state.update { it.copy(selectedProduct = product) }
    }

    /** Закрытие шторки описания. */
    fun onSheetDismiss() {
        _state.update { it.copy(selectedProduct = null) }
    }

    /**
     * Кнопка «Добавить / Убрать» на карточке: добавляет товар или убирает его из корзины.
     *
     * @param product товар, на который нажали.
     */
    fun onToggleCart(product: Product) {
        if (_state.value.isCartBusy) return
        viewModelScope.launch {
            _state.update { it.copy(isCartBusy = true) }
            toggleCartItem(product.id, _state.value.cart)
                .onSuccess { list -> _state.update { it.copy(cart = list) } }
                .onFailure { error -> _events.send(HomeEvent.ShowError(error)) }
            _state.update { it.copy(isCartBusy = false) }
        }
    }

    /** Кнопка в шторке: меняет состояние корзины для открытого товара и закрывает шторку. */
    fun onToggleSelected() {
        val product = _state.value.selectedProduct ?: return
        onSheetDismiss()
        onToggleCart(product)
    }
}