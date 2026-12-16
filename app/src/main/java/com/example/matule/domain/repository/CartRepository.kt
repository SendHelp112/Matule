package com.example.matule.domain.repository

import com.example.matule.domain.model.AppResult
import com.example.matule.domain.model.CartItem

/** Корзина текущего пользователя. */
interface CartRepository {

    /** Возвращает все позиции корзины вместе с данными товаров. */
    suspend fun getCart(): AppResult<List<CartItem>>

    /**
     * Добавляет товар в корзину в количестве одной штуки.
     *
     * @param productId идентификатор добавляемого товара.
     */
    suspend fun addToCart(productId: String): AppResult<Unit>

    /**
     * Меняет количество в позиции корзины.
     *
     * @param itemId идентификатор позиции корзины.
     * @param count новое количество, не меньше 1.
     */
    suspend fun updateCount(itemId: String, count: Int): AppResult<Unit>

    /**
     * Удаляет позицию из корзины.
     *
     * @param itemId идентификатор позиции корзины.
     */
    suspend fun removeItem(itemId: String): AppResult<Unit>
}