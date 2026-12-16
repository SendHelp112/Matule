package com.example.matule.domain.repository

import com.example.matule.domain.model.HomeSnapshot
import com.example.matule.domain.model.Product
import com.example.matule.domain.model.Promotion

/** Локальное хранилище данных Главной (кэш на случай, когда сервер недоступен). */
interface HomeCache {

    /** Возвращает сохранённое содержимое; пустое, если кэша ещё нет. */
    fun load(): HomeSnapshot

    /**
     * Сохраняет акции.
     *
     * @param promotions акции последней успешной загрузки.
     */
    fun savePromotions(promotions: List<Promotion>)

    /**
     * Сохраняет товары.
     *
     * @param products товары последней успешной загрузки (без фильтра и поиска).
     */
    fun saveProducts(products: List<Product>)
}