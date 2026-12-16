package com.example.matule.data.repository

import com.example.matule.domain.model.AppResult
import com.example.matule.domain.model.Product
import com.example.matule.domain.model.ProductCategory
import com.example.matule.domain.model.Promotion
import com.example.matule.domain.model.onSuccess
import com.example.matule.domain.repository.CatalogRepository
import com.example.matule.domain.repository.HomeCache

/**
 * Обёртка над [CatalogRepository]: возвращает данные как есть, а удачные ответы сервера
 * дополнительно сохраняет в кэш Главной. В кэш попадают только акции и полный каталог
 * (без категории и поиска), то есть то, что показывает Главная при открытии.
 *
 * @param delegate настоящий репозиторий, который ходит на сервер.
 * @param cache кэш Главной.
 */
class CachingCatalogRepository(
    private val delegate: CatalogRepository,
    private val cache: HomeCache
) : CatalogRepository {

    override suspend fun getPromotions(): AppResult<List<Promotion>> =
        delegate.getPromotions().onSuccess { cache.savePromotions(it) }

    override suspend fun getProducts(
        category: ProductCategory,
        query: String
    ): AppResult<List<Product>> =
        delegate.getProducts(category, query).onSuccess {
            if (category == ProductCategory.All && query.isBlank()) cache.saveProducts(it)
        }
}