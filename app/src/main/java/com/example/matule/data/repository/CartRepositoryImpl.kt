package com.example.matule.data.repository

import com.example.matule.data.remote.cartItemCreate
import com.example.matule.data.remote.toAppResult
import com.example.matule.data.remote.toDomain
import com.example.matule.domain.model.AppResult
import com.example.matule.domain.model.CartItem
import com.example.matule.domain.repository.CartRepository
import com.example.network.service.CartService

/**
 * Реализация [CartRepository] поверх сетевой библиотеки.
 *
 * @property cartService Сервис корзины.
 * @property currentUserId Возвращает идентификатор текущего пользователя или null.
 */
class CartRepositoryImpl(
    private val cartService: CartService,
    private val currentUserId: () -> String?
) : CartRepository {

    override suspend fun getCart(): AppResult<List<CartItem>> =
        cartService.getCart().toAppResult { response ->
            response.items.mapNotNull { it.toDomain() }
        }

    override suspend fun addToCart(productId: String): AppResult<Unit> =
        withUser(currentUserId()) { userId ->
            cartService.addToCart(cartItemCreate(userId, productId)).toAppResult { }
        }

    override suspend fun updateCount(itemId: String, count: Int): AppResult<Unit> =
        cartService.updateCartItem(itemId, count).toAppResult { }

    override suspend fun removeItem(itemId: String): AppResult<Unit> =
        cartService.removeCartItem(itemId).toAppResult { }
}