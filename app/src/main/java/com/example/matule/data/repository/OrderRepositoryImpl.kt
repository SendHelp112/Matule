package com.example.matule.data.repository

import com.example.matule.data.remote.toAppResult
import com.example.matule.data.remote.toOrderCreate
import com.example.matule.domain.model.AppResult
import com.example.matule.domain.model.CartItem
import com.example.matule.domain.repository.OrderRepository
import com.example.network.service.OrderService

/**
 * Реализация [OrderRepository] поверх сетевой библиотеки.
 *
 * @property orderService Сервис заказов.
 * @property currentUserId Возвращает идентификатор текущего пользователя или null.
 */
class OrderRepositoryImpl(
    private val orderService: OrderService,
    private val currentUserId: () -> String?
) : OrderRepository {

    override suspend fun createOrder(items: List<CartItem>): AppResult<Unit> =
        withUser(currentUserId()) { userId ->
            orderService.createOrder(items.toOrderCreate(userId)).toAppResult { }
        }
}