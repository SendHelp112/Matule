package com.example.matule.domain.model

import java.time.LocalDate

/** Пол пользователя. Подписи для экрана задаёт слой представления. */
enum class Gender { MALE, FEMALE }

/**
 * Профиль пользователя.
 *
 * @property id Идентификатор.
 * @property email Электронная почта.
 * @property firstName Имя.
 * @property middleName Отчество.
 * @property lastName Фамилия.
 * @property birthDate Дата рождения.
 * @property gender Пол.
 */
data class UserProfile(
    val id: String,
    val email: String,
    val firstName: String,
    val middleName: String,
    val lastName: String,
    val birthDate: LocalDate,
    val gender: Gender
)

/**
 * Данные для регистрации нового пользователя.
 *
 * @property email Электронная почта.
 * @property password Пароль.
 * @property firstName Имя.
 * @property middleName Отчество.
 * @property lastName Фамилия.
 * @property birthDate Дата рождения.
 * @property gender Пол.
 */
data class RegistrationData(
    val email: String,
    val password: String,
    val firstName: String,
    val middleName: String,
    val lastName: String,
    val birthDate: LocalDate,
    val gender: Gender
)