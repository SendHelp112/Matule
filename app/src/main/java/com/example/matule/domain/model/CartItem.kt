package com.example.matule.domain.model

/**
 * Позиция корзины.
 *
 * @param id идентификатор позиции корзины (не товара).
 * @param product товар в этой позиции.
 * @param count количество, не меньше 1.
 */
data class CartItem(
    val id: String,
    val product: Product,
    val count: Int
) {
    /** Стоимость позиции: цена товара, умноженная на количество. */
    val sum: Double get() = product.price * count
}

/** Общая сумма всех позиций корзины. */
fun List<CartItem>.totalSum(): Double = sumOf { it.sum }