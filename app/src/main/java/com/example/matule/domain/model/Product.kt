package com.example.matule.domain.model

/**
 * Товар каталога.
 *
 * @param id идентификатор товара.
 * @param title название.
 * @param description полное описание (показывается в шторке).
 * @param consumption примерный расход, например «80-90 г».
 * @param price цена в рублях.
 * @param type подпись в карточке, например «Мужская одежда»; пустая строка, если не задана.
 */
data class Product(
    val id: String,
    val title: String,
    val description: String,
    val consumption: String,
    val price: Double,
    val type: String
)