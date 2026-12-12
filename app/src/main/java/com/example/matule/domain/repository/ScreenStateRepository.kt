package com.example.matule.domain.repository

/** Запоминает последний открытый экран, чтобы вернуть его после перезапуска приложения. */
interface ScreenStateRepository {

    /** Возвращает идентификатор последнего открытого экрана или `null`. */
    fun getLastScreen(): String?

    /**
     * Сохраняет идентификатор последнего открытого экрана.
     *
     * @param screen Идентификатор экрана.
     */
    fun saveLastScreen(screen: String)

    /** Забывает последний экран. */
    fun clear()
}