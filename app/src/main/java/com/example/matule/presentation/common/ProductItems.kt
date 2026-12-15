package com.example.matule.presentation.common

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.example.matule.domain.model.Product
import com.example.uikit.components.AppProductCard
import com.example.uikit.ui.accent
import com.example.uikit.ui.description
import com.example.uikit.ui.spacing20
import com.example.uikit.ui.textRegular

/**
 * Добавляет в ленту [androidx.compose.foundation.lazy.LazyColumn] карточки товаров.
 * Если товаров нет: показывает индикатор загрузки или надпись «Ничего не найдено».
 * Общая для Главной и Каталога.
 *
 * @param products товары для показа.
 * @param isLoading true, пока идёт загрузка.
 * @param isInCart возвращает true, если товар с данным идентификатором лежит в корзине.
 * @param onProductClick вызывается при нажатии на карточку.
 * @param onToggleCart вызывается при нажатии на кнопку «Добавить / Убрать».
 */
fun LazyListScope.productItems(
    products: List<Product>,
    isLoading: Boolean,
    isInCart: (String) -> Boolean,
    onProductClick: (Product) -> Unit,
    onToggleCart: (Product) -> Unit
) {
    when {
        products.isNotEmpty() -> items(products, key = { it.id }) { product ->
            AppProductCard(
                title = product.title,
                category = product.type,
                price = product.price.toPriceText(),
                inCart = isInCart(product.id),
                onButtonClick = { onToggleCart(product) },
                modifier = Modifier
                    .padding(horizontal = spacing20)
                    .clickable { onProductClick(product) }
            )
        }
        isLoading -> item {
            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = accent)
            }
        }
        else -> item {
            Text(
                text = "Ничего не найдено",
                style = textRegular,
                color = description,
                modifier = Modifier.padding(horizontal = spacing20)
            )
        }
    }
}