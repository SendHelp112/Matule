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