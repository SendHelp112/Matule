package com.example.matule.domain.repository

/** PIN-код для входа в приложение (хранится только на устройстве). */
interface PinRepository {

    /** Возвращает `true`, если PIN-код уже создан. */
    fun hasPin(): Boolean

    /**
     * Сохраняет новый PIN-код (в виде хэша, сам код не хранится).
     *
     * @param pin PIN-код.
     */
    fun savePin(pin: String)

    /**
     * Проверяет введённый PIN-код.
     *
     * @param pin Введённый код.
     * @return `true`, если код совпадает с сохранённым.
     */
    fun verifyPin(pin: String): Boolean

    /** Удаляет PIN-код. */
    fun clear()
}