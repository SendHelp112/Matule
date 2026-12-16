package com.example.matule.domain.usecase

import com.example.matule.domain.model.AppResult
import com.example.matule.domain.model.CartItem
import com.example.matule.domain.repository.CartRepository

/**
 * Получение содержимого корзины.
 *
 * @param repository корзина пользователя.
 */
class GetCartUseCase(private val repository: CartRepository) {
    /** Возвращает позиции корзины. */
    suspend operator fun invoke(): AppResult<List<CartItem>> = repository.getCart()
}

/**
 * Добавление товара в корзину.
 *
 * @param repository корзина пользователя.
 */
class AddToCartUseCase(private val repository: CartRepository) {
    /** Добавляет товар [productId] в количестве одной штуки. */
    suspend operator fun invoke(productId: String): AppResult<Unit> =
        repository.addToCart(productId)
}

/**
 * Изменение количества в позиции корзины.
 *
 * @param repository корзина пользователя.
 */
class ChangeCartCountUseCase(private val repository: CartRepository) {
    /** Устанавливает количество [count] для позиции [itemId]; значения меньше 1 не отправляются. */
    suspend operator fun invoke(itemId: String, count: Int): AppResult<Unit> =
        repository.updateCount(itemId, count.coerceAtLeast(1))
}

/**
 * Удаление позиции из корзины.
 *
 * @param repository корзина пользователя.
 */
class RemoveFromCartUseCase(private val repository: CartRepository) {
    /** Удаляет позицию [itemId]. */
    suspend operator fun invoke(itemId: String): AppResult<Unit> =
        repository.removeItem(itemId)
}

/**
 * Переключение товара в корзине: если товар уже лежит в корзине, убирает его, иначе добавляет.
 * После изменения сразу запрашивает свежую корзину, чтобы экран показал актуальное состояние.
 *
 * @param addToCart сценарий добавления в корзину.
 * @param removeFromCart сценарий удаления из корзины.
 * @param getCart сценарий получения корзины.
 */
class ToggleCartItemUseCase(
    private val addToCart: AddToCartUseCase,
    private val removeFromCart: RemoveFromCartUseCase,
    private val getCart: GetCartUseCase
) {
    /**
     * Выполняет переключение.
     *
     * @param productId идентификатор товара, на который нажали.
     * @param cart текущее содержимое корзины, по нему определяется, есть ли товар в корзине.
     * @return новое содержимое корзины или ошибку.
     */
    suspend operator fun invoke(
        productId: String,
        cart: List<CartItem>
    ): AppResult<List<CartItem>> {
        val existing = cart.firstOrNull { it.product.id == productId }
        val result = if (existing != null) removeFromCart(existing.id) else addToCart(productId)
        return when (result) {
            is AppResult.Success -> getCart()
            is AppResult.Failure -> result
        }
    }
}
/**
 * Полная очистка корзины: удаляет все переданные позиции по одной.
 * Останавливается на первой ошибке.
 *
 * @param removeFromCart сценарий удаления позиции из корзины.
 */
class ClearCartUseCase(private val removeFromCart: RemoveFromCartUseCase) {
    /**
     * Удаляет позиции.
     *
     * @param items позиции корзины, которые нужно удалить.
     */
    suspend operator fun invoke(items: List<CartItem>): AppResult<Unit> {
        for (item in items) {
            val result = removeFromCart(item.id)
            if (result is AppResult.Failure) return result
        }
        return AppResult.Success(Unit)
    }
}