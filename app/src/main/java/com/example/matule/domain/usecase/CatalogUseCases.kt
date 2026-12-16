package com.example.matule.domain.usecase

import com.example.matule.domain.model.AppResult
import com.example.matule.domain.model.Product
import com.example.matule.domain.model.ProductCategory
import com.example.matule.domain.model.Promotion
import com.example.matule.domain.repository.CatalogRepository
import com.example.matule.domain.model.HomeSnapshot
import com.example.matule.domain.repository.HomeCache

/**
 * Получение акций для главного экрана.
 *
 * @param repository источник каталога.
 */
class GetPromotionsUseCase(private val repository: CatalogRepository) {
    /** Возвращает список акций. */
    suspend operator fun invoke(): AppResult<List<Promotion>> = repository.getPromotions()
}

/**
 * Получение товаров с фильтром по категории и поиском.
 *
 * @param repository источник каталога.
 */
class GetProductsUseCase(private val repository: CatalogRepository) {
    /**
     * Возвращает товары.
     *
     * @param category категория; по умолчанию все.
     * @param query текст поиска по названию; по умолчанию пустой.
     */
    suspend operator fun invoke(
        category: ProductCategory = ProductCategory.All,
        query: String = ""
    ): AppResult<List<Product>> = repository.getProducts(category, query.trim())
}

/**
 * Получение сохранённого содержимого Главной, чтобы показать его до ответа сервера.
 *
 * @param cache локальное хранилище Главной.
 */
class GetHomeCacheUseCase(private val cache: HomeCache) {
    /** Возвращает сохранённые акции и товары. */
    operator fun invoke(): HomeSnapshot = cache.load()
}