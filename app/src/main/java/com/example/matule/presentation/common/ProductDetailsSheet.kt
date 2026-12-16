package com.example.matule.presentation.common

import androidx.compose.runtime.Composable
import com.example.matule.domain.model.Product
import com.example.uikit.components.AppBottomSheet
import com.example.uikit.components.AppButtonStyle
import com.example.uikit.components.AppProductDetails

/**
 * Шторка с описанием товара. Общая для Главной и Каталога.
 * Кнопка внизу добавляет товар в корзину или убирает его оттуда.
 *
 * @param product товар, описание которого показывается.
 * @param inCart true, если товар уже в корзине: кнопка становится «Убрать из корзины».
 * @param onToggleCart вызывается при нажатии на кнопку.
 * @param onDismiss вызывается при закрытии шторки.
 */
@Composable
fun ProductDetailsSheet(
    product: Product,
    inCart: Boolean,
    onToggleCart: () -> Unit,
    onDismiss: () -> Unit
) {
    AppBottomSheet(onDismiss = onDismiss, title = product.title) {
        AppProductDetails(
            description = product.description,
            consumption = product.consumption,
            actionText = if (inCart) {
                "Убрать из корзины"
            } else {
                "Добавить за ${product.price.toPriceText()}"
            },
            actionStyle = if (inCart) AppButtonStyle.Outlined else AppButtonStyle.Primary,
            onAction = onToggleCart
        )
    }
}