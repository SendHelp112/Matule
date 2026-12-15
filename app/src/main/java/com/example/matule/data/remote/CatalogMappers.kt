package com.example.matule.data.remote

import com.example.matule.domain.model.CartItem
import com.example.matule.domain.model.NewProject
import com.example.matule.domain.model.Product
import com.example.matule.domain.model.ProductCategory
import com.example.matule.domain.model.Project
import com.example.matule.domain.model.ProjectAudience
import com.example.matule.domain.model.ProjectCategory
import com.example.matule.domain.model.ProjectType
import com.example.matule.domain.model.Promotion
import com.example.matule.domain.model.totalSum
import com.example.network.model.CartItemCreate
import com.example.network.model.ImageUpload
import com.example.network.model.OrderCreate
import com.example.network.model.OrderItem
import com.example.network.service.FileUrlProvider
import java.time.LocalDate
import com.example.network.model.CartItem as NetworkCartItem
import com.example.network.model.Product as NetworkProduct
import com.example.network.model.ProductCategory as NetworkProductCategory
import com.example.network.model.Project as NetworkProject
import com.example.network.model.ProjectAudience as NetworkProjectAudience
import com.example.network.model.ProjectCategory as NetworkProjectCategory
import com.example.network.model.ProjectCreate
import com.example.network.model.ProjectType as NetworkProjectType
import com.example.network.model.Promotion as NetworkPromotion

/**
 * Формат даты, который ждёт сервер: `2026-11-26 00:00:00.000Z`.
 * Время всегда полночь, потому что в приложении даты без времени.
 */
internal fun LocalDate.toServerDate(): String = "$this 00:00:00.000Z"

/**
 * Собирает ссылку на файл записи или возвращает null, если файла нет.
 *
 * @param collectionId Идентификатор коллекции записи.
 * @param recordId Идентификатор записи.
 * @param fileName Имя файла из поля записи; пустая строка означает «файла нет».
 */
internal fun FileUrlProvider.urlOrNull(
    collectionId: String,
    recordId: String,
    fileName: String
): String? = if (fileName.isBlank()) null else getFileUrl(collectionId, recordId, fileName)

/** Преобразует акцию сервера в доменную: пустые значения становятся null. */
internal fun NetworkPromotion.toDomain(fileUrlProvider: FileUrlProvider): Promotion = Promotion(
    id = id,
    title = title,
    price = price.takeIf { it > 0.0 },
    colorStart = colorStart.ifBlank { null },
    colorEnd = colorEnd.ifBlank { null },
    imageUrl = fileUrlProvider.urlOrNull(collectionId, id, image)
)

/** Преобразует товар сервера в доменный. */
internal fun NetworkProduct.toDomain(): Product = Product(
    id = id,
    title = title,
    description = description,
    consumption = consumption,
    price = price,
    type = type
)

/**
 * Преобразует позицию корзины в доменную.
 * Возвращает null, если сервер не подставил товар (запрос был без `expand=product`).
 */
internal fun NetworkCartItem.toDomain(): CartItem? {
    val networkProduct = expand?.product ?: return null
    return CartItem(id = id, product = networkProduct.toDomain(), count = count)
}

/** Преобразует проект сервера в доменный. */
internal fun NetworkProject.toDomain(fileUrlProvider: FileUrlProvider): Project = Project(
    id = id,
    type = type.value,
    title = title,
    startDate = parseServerDate(startDate),
    endDate = parseServerDate(endDate),
    audience = audience.value,
    source = source,
    category = category.value,
    imageUrl = fileUrlProvider.urlOrNull(collectionId, id, image)
)

/** Категория для запроса; null означает «без фильтра» (для [ProductCategory.All]). */
internal fun ProductCategory.toNetwork(): NetworkProductCategory? = when (this) {
    ProductCategory.All -> null
    ProductCategory.Women -> NetworkProductCategory.WOMEN
    ProductCategory.Men -> NetworkProductCategory.MEN
}

/** Преобразует новый проект в запрос создания. */
internal fun NewProject.toCreate(userId: String): ProjectCreate = ProjectCreate(
    user = userId,
    type = type.toNetwork(),
    title = title.trim(),
    startDate = startDate.toServerDate(),
    endDate = endDate.toServerDate(),
    audience = audience.toNetwork(),
    source = source.trim(),
    category = category.toNetwork(),
    image = ImageUpload(
        fileName = photo.fileName,
        mimeType = photo.mimeType,
        bytes = photo.bytes
    )
)

/** Преобразует корзину в запрос оформления заказа; сумму считает сам. */
internal fun List<CartItem>.toOrderCreate(userId: String): OrderCreate = OrderCreate(
    user = userId,
    total = totalSum(),
    items = map {
        OrderItem(
            productId = it.product.id,
            title = it.product.title,
            price = it.product.price,
            count = it.count
        )
    }
)

/** Запрос добавления в корзину: одна штука товара [productId] для пользователя [userId]. */
internal fun cartItemCreate(userId: String, productId: String): CartItemCreate =
    CartItemCreate(user = userId, product = productId, count = 1)

private fun ProjectType.toNetwork(): NetworkProjectType = when (this) {
    ProjectType.Sweater -> NetworkProjectType.SWEATER
    ProjectType.Hat -> NetworkProjectType.HAT
    ProjectType.Socks -> NetworkProjectType.SOCKS
    ProjectType.Scarf -> NetworkProjectType.SCARF
}

private fun ProjectAudience.toNetwork(): NetworkProjectAudience = when (this) {
    ProjectAudience.Women -> NetworkProjectAudience.WOMEN
    ProjectAudience.Men -> NetworkProjectAudience.MEN
    ProjectAudience.Kids -> NetworkProjectAudience.CHILDREN
}

private fun ProjectCategory.toNetwork(): NetworkProjectCategory = when (this) {
    ProjectCategory.Clothes -> NetworkProjectCategory.CLOTHES
    ProjectCategory.Accessories -> NetworkProjectCategory.ACCESSORIES
}