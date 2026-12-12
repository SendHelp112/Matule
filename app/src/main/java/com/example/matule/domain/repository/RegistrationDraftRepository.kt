package com.example.matule.domain.repository

import com.example.matule.domain.model.RegistrationDraft

/** Хранилище черновика регистрации на устройстве. */
interface RegistrationDraftRepository {

    /** Возвращает сохранённый черновик (пустой, если ничего не сохранено). */
    fun get(): RegistrationDraft

    /**
     * Сохраняет черновик.
     *
     * @param draft Черновик для сохранения.
     */
    fun save(draft: RegistrationDraft)

    /** Удаляет черновик (после успешной регистрации). */
    fun clear()
}