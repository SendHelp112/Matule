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

    /** Главная. */
    const val HOME = "home"

    /** Каталог. */
    const val CATALOG = "catalog"

    /** Корзина. */
    const val CART = "cart"

    /** Список проектов. */
    const val PROJECTS = "projects"

    /** Создание проекта. */
    const val PROJECT_CREATE = "project_create"

    /** Просмотр проекта; `{projectId}` подставляется при переходе. */
    const val PROJECT_DETAILS = "project/{projectId}"

    /**
     * Адрес экрана просмотра конкретного проекта.
     *
     * @param id идентификатор проекта.
     */
    fun projectDetails(id: String) = "project/$id"
    /** Профиль. */
    const val PROFILE = "profile"

    /** Политика конфиденциальности (PDF). */
    const val POLICY = "policy"

    /** Пользовательское соглашение (PDF). */
    const val AGREEMENT = "agreement"

    /** Экраны, которые открываются без входа. После перезапуска их можно восстановить. */
    val guest = setOf(LOGIN, PROFILE_CREATE, PROFILE_PASSWORD)

    /** Экраны, доступные после входа и PIN-кода. После перезапуска (и ввода PIN) их можно восстановить. */
    val authorized = setOf(HOME, CATALOG, PROJECTS, PROFILE)

    /** Экраны, последний из которых запоминается между запусками приложения. */
    val restorable = guest + authorized
}