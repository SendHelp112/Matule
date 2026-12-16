package com.example.matule.presentation.common

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.example.matule.domain.model.ProductCategory
import com.example.uikit.components.AppChip
import com.example.uikit.ui.spacing20
import com.example.uikit.ui.spacing8

/**
 * Горизонтальный ряд чипов-категорий («Все», «Женщинам», «Мужчинам»).
 * Общий для Главной и Каталога.
 *
 * @param selected выбранная категория.
 * @param onSelect вызывается при нажатии на чип, получает категорию.
 * @param modifier модификатор для внешних настроек.
 */
@Composable
fun CategoryChips(
    selected: ProductCategory,
    onSelect: (ProductCategory) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyRow(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(spacing8),
        contentPadding = PaddingValues(horizontal = spacing20)
    ) {
        items(items = ProductCategory.entries, key = { it.name }) { category ->
            AppChip(
                text = category.title,
                selected = category == selected,
                onClick = { onSelect(category) }
            )
        }
    }
}