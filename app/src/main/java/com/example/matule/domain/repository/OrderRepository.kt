package com.example.matule.domain.repository

import com.example.matule.domain.model.AppResult
import com.example.matule.domain.model.CartItem

/** Оформление заказов. */
interface OrderRepository {

    /**
     * Создаёт заказ из переданных позиций корзины. Корзину не очищает.
     *
     * @param items позиции, из которых состоит заказ.
     */
    suspend fun createOrder(items: List<CartItem>): AppResult<Unit>
}