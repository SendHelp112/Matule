package com.example.matule.domain.validation

/** Правила проверки данных, введённых пользователем. Не зависят от Android. */
object Validators {

    /**
     * Почта в виде `name@domenname.ru`: имя и домен состоят только из маленьких
     * латинских букв и цифр, зона только из маленьких букв.
     */
    private val EMAIL_REGEX = Regex("^[a-z0-9]+@[a-z0-9]+\\.[a-z]+$")

    /**
     * Проверяет почту.
     *
     * @param email Введённая почта (без пробелов по краям).
     * @return `true`, если почта соответствует шаблону.
     */
    fun isEmailValid(email: String): Boolean = EMAIL_REGEX.matches(email)
}