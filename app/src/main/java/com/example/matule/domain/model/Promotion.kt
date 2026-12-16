package com.example.matule.domain.model

/**
 * Акция или новость на главном экране.
 *
 * @param id идентификатор акции.
 * @param title название акции.
 * @param price цена; null, если у акции цены нет.
 * @param colorStart HEX-цвет начала градиента, например «#8EDDE8»; null, если не задан.
 * @param colorEnd HEX-цвет конца градиента; null, если не задан.
 * @param imageUrl готовая ссылка на картинку; null, если картинки нет.
 */
data class Promotion(
    val id: String,
    val title: String,
    val price: Double?,
    val colorStart: String?,
    val colorEnd: String?,
    val imageUrl: String?
)