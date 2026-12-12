package com.example.matule.presentation.navigation

/** Идентификаторы экранов приложения. */
object Routes {
    /** Заставка. */
    const val SPLASH = "splash"

    /** Вход и регистрация. */
    const val LOGIN = "login"

    /** Создание профиля (регистрация, шаг 1). */
    const val PROFILE_CREATE = "profile_create"

    /** Создание пароля профиля (регистрация, шаг 2). */
    const val PROFILE_PASSWORD = "profile_password"

    /** Создание PIN-кода для входа в приложение. */
    const val PIN_CREATE = "pin_create"

    /** Вход по PIN-коду или биометрии. */
    const val PIN_ENTER = "pin_enter"

    /** Профиль. */
    const val PROFILE = "profile"
}