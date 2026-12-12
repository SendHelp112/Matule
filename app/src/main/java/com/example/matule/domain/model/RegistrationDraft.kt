package com.example.matule.domain.model

import java.time.LocalDate

/**
 * Черновик регистрации: данные, введённые на экране «Создание профиля».
 * Хранится на устройстве, поэтому не теряется при перезапуске приложения.
 *
 * @property firstName Имя.
 * @property middleName Отчество.
 * @property lastName Фамилия.
 * @property birthDate Дата рождения; `null`, если не выбрана.
 * @property gender Пол; `null`, если не выбран.
 * @property email Электронная почта.
 */
data class RegistrationDraft(
    val firstName: String = "",
    val middleName: String = "",
    val lastName: String = "",
    val birthDate: LocalDate? = null,
    val gender: Gender? = null,
    val email: String = ""
) {
    /**
     * Собирает данные для регистрации из черновика и пароля.
     *
     * @param password Пароль, введённый на экране «Создание пароля профиля».
     * @return Данные для регистрации или `null`, если какое-то поле черновика не заполнено.
     */
    fun toRegistrationData(password: String): RegistrationData? {
        val date = birthDate ?: return null
        val selectedGender = gender ?: return null
        if (firstName.isBlank() || middleName.isBlank() || lastName.isBlank() || email.isBlank()) {
            return null
        }
        return RegistrationData(
            email = email.trim(),
            password = password,
            firstName = firstName.trim(),
            middleName = middleName.trim(),
            lastName = lastName.trim(),
            birthDate = date,
            gender = selectedGender
        )
    }
}