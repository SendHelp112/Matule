package com.example.matule.data.local

import android.content.Context

/**
 * Обёртка над `SharedPreferences`: единое место для чтения и записи строк на устройстве.
 *
 * @param context Контекст приложения.
 */
class AppPreferences(context: Context) {

    private val prefs = context.getSharedPreferences(FILE_NAME, Context.MODE_PRIVATE)

    /**
     * Читает строку.
     *
     * @param key Ключ.
     * @return Значение или `null`, если ключа нет.
     */
    fun getString(key: String): String? = prefs.getString(key, null)

    /**
     * Записывает строку.
     *
     * @param key Ключ.
     * @param value Значение.
     */
    fun putString(key: String, value: String) {
        prefs.edit().putString(key, value).apply()
    }

    /**
     * Удаляет значения по ключам.
     *
     * @param keys Ключи.
     */
    fun remove(vararg keys: String) {
        val editor = prefs.edit()
        keys.forEach { editor.remove(it) }
        editor.apply()
    }

    private companion object {
        const val FILE_NAME = "matule_prefs"
    }
}

/** Ключи значений, которые приложение хранит на устройстве. */
object PrefKeys {
    const val TOKEN = "token"
    const val USER_ID = "user_id"
    const val PIN_HASH = "pin_hash"
    const val PIN_SALT = "pin_salt"
    const val LAST_SCREEN = "last_screen"
    const val DRAFT_FIRST_NAME = "draft_first_name"
    const val DRAFT_MIDDLE_NAME = "draft_middle_name"
    const val DRAFT_LAST_NAME = "draft_last_name"
    const val DRAFT_BIRTH_DATE = "draft_birth_date"
    const val DRAFT_GENDER = "draft_gender"
    const val DRAFT_EMAIL = "draft_email"
    const val NOTIFICATIONS = "notifications_enabled"

}