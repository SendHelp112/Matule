package com.example.matule.domain.repository

import com.example.matule.domain.model.Product
import com.example.matule.domain.model.ProductCategory
import com.example.matule.domain.model.Promotion
import com.example.matule.domain.model.AppResult

/** Источник акций и товаров каталога. */
interface CatalogRepository {

    /** Возвращает список акций для ленты «Акции и новости». */
    suspend fun getPromotions(): AppResult<List<Promotion>>

    /**
     * Возвращает товары каталога.
     *
     * @param category категория; [ProductCategory.All] означает «без фильтра».
     * @param query текст поиска по названию; пустая строка означает «без поиска».
     */
    suspend fun getProducts(
        category: ProductCategory = ProductCategory.All,
        query: String = ""
    ): AppResult<List<Product>>
}