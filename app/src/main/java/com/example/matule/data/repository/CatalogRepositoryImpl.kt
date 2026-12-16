package com.example.matule.data.repository

import com.example.matule.data.remote.toAppResult
import com.example.matule.data.remote.toDomain
import com.example.matule.data.remote.toNetwork
import com.example.matule.domain.model.AppResult
import com.example.matule.domain.model.Product
import com.example.matule.domain.model.ProductCategory
import com.example.matule.domain.model.Promotion
import com.example.matule.domain.repository.CatalogRepository
import com.example.network.service.FileUrlProvider
import com.example.network.service.ProductService
import com.example.network.service.PromotionService

/**
 * Реализация [CatalogRepository] поверх сетевой библиотеки.
 *
 * @property productService Сервис товаров.
 * @property promotionService Сервис акций.
 * @property fileUrlProvider Сборщик ссылок на картинки.
 */
class CatalogRepositoryImpl(
    private val productService: ProductService,
    private val promotionService: PromotionService,
    private val fileUrlProvider: FileUrlProvider
) : CatalogRepository {

    override suspend fun getPromotions(): AppResult<List<Promotion>> =
        promotionService.getPromotions().toAppResult { response ->
            response.items.map { it.toDomain(fileUrlProvider) }
        }

    override suspend fun getProducts(
        category: ProductCategory,
        query: String
    ): AppResult<List<Product>> {
        val networkCategory = category.toNetwork()
        val result = if (query.isBlank()) {
            productService.getProducts(networkCategory)
        } else {
            productService.searchProducts(query, networkCategory)
        }
        return result.toAppResult { response -> response.items.map { it.toDomain() } }
    }
}