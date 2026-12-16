package com.example.matule.domain.model

/**
 * Сохранённое содержимое Главной.
 *
 * @param promotions сохранённые акции; пусто, если кэша ещё нет.
 * @param products сохранённые товары (без фильтра); пусто, если кэша ещё нет.
 */
data class HomeSnapshot(
    val promotions: List<Promotion> = emptyList(),
    val products: List<Product> = emptyList()
)