package com.example.matule.data.local

import android.content.Context
import com.example.matule.domain.model.HomeSnapshot
import com.example.matule.domain.model.Product
import com.example.matule.domain.model.Promotion
import com.example.matule.domain.repository.HomeCache
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject

/**
 * Реализация [HomeCache] на SharedPreferences: данные хранятся в виде JSON-строк.
 *
 * @param context контекст приложения.
 */
class HomeCacheImpl(context: Context) : HomeCache {

    private val prefs = context.getSharedPreferences(FILE_NAME, Context.MODE_PRIVATE)

    override fun load(): HomeSnapshot = HomeSnapshot(
        promotions = readList(KEY_PROMOTIONS, ::promotionFromJson),
        products = readList(KEY_PRODUCTS, ::productFromJson)
    )

    override fun savePromotions(promotions: List<Promotion>) =
        writeList(KEY_PROMOTIONS, promotions, ::promotionToJson)

    override fun saveProducts(products: List<Product>) =
        writeList(KEY_PRODUCTS, products, ::productToJson)

    /**
     * Читает список из JSON-строки; при повреждённых данных возвращает пустой список.
     *
     * @param key ключ записи.
     * @param parse преобразование одного JSON-объекта в элемент списка.
     */
    private fun <T> readList(key: String, parse: (JSONObject) -> T): List<T> {
        val raw = prefs.getString(key, null) ?: return emptyList()
        return try {
            val array = JSONArray(raw)
            List(array.length()) { parse(array.getJSONObject(it)) }
        } catch (e: JSONException) {
            emptyList()
        }
    }

    /**
     * Записывает список в виде JSON-строки.
     *
     * @param key ключ записи.
     * @param items элементы для записи.
     * @param toJson преобразование одного элемента в JSON-объект.
     */
    private fun <T> writeList(key: String, items: List<T>, toJson: (T) -> JSONObject) {
        val array = JSONArray()
        items.forEach { array.put(toJson(it)) }
        prefs.edit().putString(key, array.toString()).apply()
    }

    private fun promotionToJson(p: Promotion) = JSONObject().apply {
        put("id", p.id)
        put("title", p.title)
        p.price?.let { put("price", it) }
        p.colorStart?.let { put("colorStart", it) }
        p.colorEnd?.let { put("colorEnd", it) }
        p.imageUrl?.let { put("imageUrl", it) }
    }

    private fun promotionFromJson(o: JSONObject) = Promotion(
        id = o.getString("id"),
        title = o.getString("title"),
        price = if (o.has("price")) o.getDouble("price") else null,
        colorStart = o.optString("colorStart").takeIf { it.isNotEmpty() },
        colorEnd = o.optString("colorEnd").takeIf { it.isNotEmpty() },
        imageUrl = o.optString("imageUrl").takeIf { it.isNotEmpty() }
    )

    private fun productToJson(p: Product) = JSONObject().apply {
        put("id", p.id)
        put("title", p.title)
        put("description", p.description)
        put("consumption", p.consumption)
        put("price", p.price)
        put("type", p.type)
    }

    private fun productFromJson(o: JSONObject) = Product(
        id = o.getString("id"),
        title = o.getString("title"),
        description = o.getString("description"),
        consumption = o.getString("consumption"),
        price = o.getDouble("price"),
        type = o.getString("type")
    )

    private companion object {
        const val FILE_NAME = "home_cache"
        const val KEY_PROMOTIONS = "promotions"
        const val KEY_PRODUCTS = "products"
    }
}