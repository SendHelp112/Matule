package com.example.matule.presentation.catalog

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.matule.domain.model.AppError
import com.example.matule.domain.model.CartItem
import com.example.matule.domain.model.Product
import com.example.matule.domain.model.ProductCategory
import com.example.matule.domain.model.onFailure
import com.example.matule.domain.model.onSuccess
import com.example.matule.domain.model.totalSum
import com.example.matule.domain.usecase.GetCartUseCase
import com.example.matule.domain.usecase.GetProductsUseCase
import com.example.matule.domain.usecase.ToggleCartItemUseCase
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Пауза после последнего введённого символа, после которой запускается поиск (мс). */
private const val SEARCH_DELAY_MS = 400L

/**
 * Состояние экрана «Каталог».
 *
 * @param query текст в поле поиска.
 * @param category выбранная категория (чип).
 * @param products найденные товары.
 * @param cart текущая корзина: по ней кнопки на карточках и кнопка «В корзину».
 * @param isLoading true, пока идёт загрузка товаров.
 * @param isCartBusy true, пока выполняется добавление или удаление (защита от двойного нажатия).
 * @param selectedProduct товар, для которого открыта шторка описания; null, если шторка закрыта.
 */
data class CatalogUiState(
    val query: String = "",
    val category: ProductCategory = ProductCategory.All,
    val products: List<Product> = emptyList(),
    val cart: List<CartItem> = emptyList(),
    val isLoading: Boolean = false,
    val isCartBusy: Boolean = false,
    val selectedProduct: Product? = null
) {
    /** Лежит ли товар [productId] в корзине. */
    fun isInCart(productId: String): Boolean = cart.any { it.product.id == productId }

    /** Сумма корзины для кнопки «В корзину». */
    val cartTotal: Double get() = cart.totalSum()
}

/** Одноразовые события экрана «Каталог». */
sealed interface CatalogEvent {
    /**
     * Нужно показать уведомление об ошибке.
     *
     * @param error ошибка, которую показать пользователю.
     */
    data class ShowError(val error: AppError) : CatalogEvent
}

/**
 * Логика экрана «Каталог»: поиск по названию, фильтр по категории, шторка описания,
 * кнопка «Добавить / Убрать» и сумма корзины.
 *
 * @param getProducts сценарий получения товаров.
 * @param getCart сценарий получения корзины.
 * @param toggleCartItem сценарий «добавить или убрать».
 */
class CatalogViewModel(
    private val getProducts: GetProductsUseCase,
    private val getCart: GetCartUseCase,
    private val toggleCartItem: ToggleCartItemUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(CatalogUiState())

    /** Текущее состояние экрана. */
    val state: StateFlow<CatalogUiState> = _state.asStateFlow()

    private val _events = Channel<CatalogEvent>(Channel.BUFFERED)

    /** Одноразовые события (ошибки). */
    val events: Flow<CatalogEvent> = _events.receiveAsFlow()

    private var searchJob: Job? = null

    init {
        reloadProducts(withDelay = false)
    }

    /**
     * Изменение текста поиска. Запрос уходит на сервер после небольшой паузы в наборе.
     *
     * @param query новый текст поиска.
     */
    fun onQueryChange(query: String) {
        _state.update { it.copy(query = query) }
        reloadProducts(withDelay = true)
    }

    /**
     * Выбор категории: сразу перезагружает список с учётом текста поиска.
     *
     * @param category выбранная категория.
     */
    fun onCategoryChange(category: ProductCategory) {
        if (category == _state.value.category) return
        _state.update { it.copy(category = category) }
        reloadProducts(withDelay = false)
    }

    /** Перечитывает корзину с сервера (вызывается при каждом возврате на экран). */
    fun refreshCart() {
        viewModelScope.launch {
            getCart()
                .onSuccess { list -> _state.update { it.copy(cart = list) } }
                .onFailure { error -> _events.send(CatalogEvent.ShowError(error)) }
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
                .onFailure { error -> _events.send(CatalogEvent.ShowError(error)) }
            _state.update { it.copy(isCartBusy = false) }
        }
    }

    /** Кнопка в шторке: меняет состояние корзины для открытого товара и закрывает шторку. */
    fun onToggleSelected() {
        val product = _state.value.selectedProduct ?: return
        onSheetDismiss()
        onToggleCart(product)
    }

    /**
     * Загружает товары по текущим категории и тексту поиска. Предыдущий незавершённый
     * запрос отменяется, чтобы устаревший ответ не затёр свежий.
     *
     * @param withDelay true: сначала подождать паузу набора (для поиска по буквам).
     */
    private fun reloadProducts(withDelay: Boolean) {
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            if (withDelay) delay(SEARCH_DELAY_MS)
            _state.update { it.copy(isLoading = true) }
            val current = _state.value
            val result = getProducts(current.category, current.query)
            ensureActive()
            result
                .onSuccess { list -> _state.update { it.copy(products = list) } }
                .onFailure { error -> _events.send(CatalogEvent.ShowError(error)) }
            _state.update { it.copy(isLoading = false) }
        }
    }
}