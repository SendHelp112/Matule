package com.example.matule.presentation.profilecreate

import androidx.lifecycle.ViewModel
import com.example.matule.domain.model.Gender
import com.example.matule.domain.model.RegistrationDraft
import com.example.matule.domain.repository.RegistrationDraftRepository
import com.example.matule.domain.validation.Validators
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import java.time.LocalDate

/**
 * Состояние экрана «Создание профиля».
 *
 * @property firstName Имя.
 * @property middleName Отчество.
 * @property lastName Фамилия.
 * @property birthDate Дата рождения; `null`, если не выбрана.
 * @property gender Пол; `null`, если не выбран.
 * @property email Почта.
 * @property emailError Текст ошибки под полем почты; `null`, если ошибки нет.
 */
data class ProfileCreateUiState(
    val firstName: String = "",
    val middleName: String = "",
    val lastName: String = "",
    val birthDate: LocalDate? = null,
    val gender: Gender? = null,
    val email: String = "",
    val emailError: String? = null
) {
    /** Кнопка «Далее» активна, когда заполнены все поля (все они обязательны). */
    val canSubmit: Boolean
        get() = firstName.isNotBlank() && middleName.isNotBlank() && lastName.isNotBlank() &&
                birthDate != null && gender != null && email.isNotBlank()
}

/** Одноразовые события экрана «Создание профиля». */
sealed interface ProfileCreateEvent {
    /** Данные верны: можно переходить к созданию пароля. */
    data object Next : ProfileCreateEvent
}

/**
 * ViewModel экрана «Создание профиля». Каждое изменение сразу сохраняется в черновик,
 * поэтому данные не теряются при перезапуске приложения.
 *
 * @property draftRepository Хранилище черновика регистрации.
 */
class ProfileCreateViewModel(
    private val draftRepository: RegistrationDraftRepository
) : ViewModel() {

    private val _state = MutableStateFlow(draftRepository.get().toUiState())

    /** Текущее состояние экрана. */
    val state: StateFlow<ProfileCreateUiState> = _state.asStateFlow()

    private val _events = Channel<ProfileCreateEvent>(Channel.BUFFERED)

    /** Одноразовые события (например, переход дальше). */
    val events: Flow<ProfileCreateEvent> = _events.receiveAsFlow()

    /** @param value Новое имя. */
    fun onFirstNameChange(value: String) = change { it.copy(firstName = value) }

    /** @param value Новое отчество. */
    fun onMiddleNameChange(value: String) = change { it.copy(middleName = value) }

    /** @param value Новая фамилия. */
    fun onLastNameChange(value: String) = change { it.copy(lastName = value) }

    /** @param value Выбранная дата рождения. */
    fun onBirthDateChange(value: LocalDate) = change { it.copy(birthDate = value) }

    /** @param value Выбранный пол. */
    fun onGenderChange(value: Gender) = change { it.copy(gender = value) }

    /** @param value Новая почта. Ошибка под полем сбрасывается. */
    fun onEmailChange(value: String) = change { it.copy(email = value, emailError = null) }

    /** Нажата кнопка «Далее»: проверяет почту и разрешает переход. */
    fun onNextClick() {
        if (!Validators.isEmailValid(_state.value.email.trim())) {
            _state.update { it.copy(emailError = "Введите почту в формате name@domenname.ru") }
            return
        }
        _events.trySend(ProfileCreateEvent.Next)
    }

    /** Применяет изменение к состоянию и сразу сохраняет черновик. */
    private fun change(transform: (ProfileCreateUiState) -> ProfileCreateUiState) {
        _state.update(transform)
        draftRepository.save(_state.value.toDraft())
    }
}

private fun RegistrationDraft.toUiState() = ProfileCreateUiState(
    firstName = firstName,
    middleName = middleName,
    lastName = lastName,
    birthDate = birthDate,
    gender = gender,
    email = email
)

private fun ProfileCreateUiState.toDraft() = RegistrationDraft(
    firstName = firstName,
    middleName = middleName,
    lastName = lastName,
    birthDate = birthDate,
    gender = gender,
    email = email
)