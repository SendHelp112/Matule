package com.example.matule.data.repository

import com.example.matule.data.local.AppPreferences
import com.example.matule.data.local.PrefKeys
import com.example.matule.domain.model.Gender
import com.example.matule.domain.model.RegistrationDraft
import com.example.matule.domain.repository.RegistrationDraftRepository
import java.time.LocalDate

/**
 * Реализация [RegistrationDraftRepository] на хранилище устройства.
 *
 * @property preferences Хранилище на устройстве.
 */
class RegistrationDraftRepositoryImpl(
    private val preferences: AppPreferences
) : RegistrationDraftRepository {

    override fun get(): RegistrationDraft = RegistrationDraft(
        firstName = preferences.getString(PrefKeys.DRAFT_FIRST_NAME).orEmpty(),
        middleName = preferences.getString(PrefKeys.DRAFT_MIDDLE_NAME).orEmpty(),
        lastName = preferences.getString(PrefKeys.DRAFT_LAST_NAME).orEmpty(),
        birthDate = preferences.getString(PrefKeys.DRAFT_BIRTH_DATE)
            ?.let { runCatching { LocalDate.parse(it) }.getOrNull() },
        gender = preferences.getString(PrefKeys.DRAFT_GENDER)
            ?.let { runCatching { Gender.valueOf(it) }.getOrNull() },
        email = preferences.getString(PrefKeys.DRAFT_EMAIL).orEmpty()
    )

    override fun save(draft: RegistrationDraft) {
        preferences.putString(PrefKeys.DRAFT_FIRST_NAME, draft.firstName)
        preferences.putString(PrefKeys.DRAFT_MIDDLE_NAME, draft.middleName)
        preferences.putString(PrefKeys.DRAFT_LAST_NAME, draft.lastName)
        preferences.putString(PrefKeys.DRAFT_EMAIL, draft.email)

        val birthDate = draft.birthDate
        if (birthDate != null) {
            preferences.putString(PrefKeys.DRAFT_BIRTH_DATE, birthDate.toString())
        } else {
            preferences.remove(PrefKeys.DRAFT_BIRTH_DATE)
        }

        val gender = draft.gender
        if (gender != null) {
            preferences.putString(PrefKeys.DRAFT_GENDER, gender.name)
        } else {
            preferences.remove(PrefKeys.DRAFT_GENDER)
        }
    }

    override fun clear() = preferences.remove(
        PrefKeys.DRAFT_FIRST_NAME,
        PrefKeys.DRAFT_MIDDLE_NAME,
        PrefKeys.DRAFT_LAST_NAME,
        PrefKeys.DRAFT_BIRTH_DATE,
        PrefKeys.DRAFT_GENDER,
        PrefKeys.DRAFT_EMAIL
    )
}