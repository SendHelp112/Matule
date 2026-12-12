package com.example.matule.domain.usecase

import com.example.matule.domain.model.AppResult
import com.example.matule.domain.model.RegistrationData
import com.example.matule.domain.model.UserProfile
import com.example.matule.domain.model.onSuccess
import com.example.matule.domain.repository.AuthRepository
import com.example.matule.domain.repository.SessionRepository

/**
 * Регистрация нового пользователя с автоматическим входом.
 *
 * @property authRepository Репозиторий авторизации.
 * @property sessionRepository Хранилище данных сессии.
 */
class RegisterUseCase(
    private val authRepository: AuthRepository,
    private val sessionRepository: SessionRepository
) {
    /**
     * @param data Данные нового пользователя.
     * @return Профиль пользователя либо ошибка.
     */
    suspend operator fun invoke(data: RegistrationData): AppResult<UserProfile> =
        authRepository.register(data)
            .onSuccess { sessionRepository.saveUserId(it.id) }
}