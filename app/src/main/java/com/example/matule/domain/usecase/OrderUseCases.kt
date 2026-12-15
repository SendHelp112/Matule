package com.example.matule.domain.usecase

import com.example.matule.domain.model.AppError
import com.example.matule.domain.model.AppResult
import com.example.matule.domain.model.CartItem
import com.example.matule.domain.repository.OrderRepository

/**
 * Оформление заказа: создаёт заказ из позиций корзины, затем очищает корзину
 * (сервер сам её не очищает).
 *
 * Если заказ создан, а очистка не удалась, результат всё равно успешный: заказ существует,
 * и пользователю не нужно показывать ошибку. Остатки корзины экран увидит при следующей загрузке.
 *
 * @param orderRepository создание заказов.
 * @param clearCart сценарий очистки корзины.
 */
class PlaceOrderUseCase(
    private val orderRepository: OrderRepository,
    private val clearCart: ClearCartUseCase
) {
    /**
     * Оформляет заказ.
     *
     * @param items позиции корзины, из которых состоит заказ.
     */
    suspend operator fun invoke(items: List<CartItem>): AppResult<Unit> {
        if (items.isEmpty()) return AppResult.Failure(AppError.Unknown("Корзина пуста"))
        return when (val result = orderRepository.createOrder(items)) {
            is AppResult.Success -> {
                clearCart(items)
                result
            }
            is AppResult.Failure -> result
        }
    }
}