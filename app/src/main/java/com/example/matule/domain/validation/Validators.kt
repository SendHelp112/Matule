package com.example.matule.domain.validation

/** Чего не хватает паролю до требований безопасности. */
enum class PasswordProblem {
    /** Короче 8 символов. */
    TOO_SHORT,

    /** Нет заглавной буквы. */
    NO_UPPERCASE,

    /** Нет строчной буквы. */
    NO_LOWERCASE,

    /** Нет цифры. */
    NO_DIGIT,

    /** Нет специального символа. */
    NO_SPECIAL
}

/** Правила проверки данных, введённых пользователем. Не зависят от Android. */
object Validators {

    /** Минимальная длина пароля. */
    const val MIN_PASSWORD_LENGTH = 8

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

    /**
     * Проверяет пароль на соответствие требованиям: не менее 8 символов,
     * заглавные и строчные буквы, цифры и специальные символы (пробелы допускаются).
     *
     * @param password Введённый пароль.
     * @return Список невыполненных требований; пустой, если пароль надёжный.
     */
    fun passwordProblems(password: String): List<PasswordProblem> = buildList {
        if (password.length < MIN_PASSWORD_LENGTH) add(PasswordProblem.TOO_SHORT)
        if (password.none { it.isUpperCase() }) add(PasswordProblem.NO_UPPERCASE)
        if (password.none { it.isLowerCase() }) add(PasswordProblem.NO_LOWERCASE)
        if (password.none { it.isDigit() }) add(PasswordProblem.NO_DIGIT)
        if (password.none { !it.isLetterOrDigit() && !it.isWhitespace() }) {
            add(PasswordProblem.NO_SPECIAL)
        }
    }
}