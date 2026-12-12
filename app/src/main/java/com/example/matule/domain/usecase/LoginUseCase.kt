package com.example.matule.domain.usecase

import com.example.matule.domain.model.AppResult
import com.example.matule.domain.model.UserProfile
import com.example.matule.domain.model.onSuccess
import com.example.matule.domain.repository.AuthRepository
import com.example.matule.domain.repository.SessionRepository

/**
 * Вход в аккаунт: запрос на сервер и сохранение идентификатора пользователя.
 *
 * @property authRepository Репозиторий авторизации.
 * @property sessionRepository Хранилище данных сессии.
 */
class LoginUseCase(
    private val authRepository: AuthRepository,
    private val sessionRepository: SessionRepository
) {
    /**
     * @param email Электронная почта.
     * @param password Пароль.
     * @return Профиль пользователя либо ошибка.
     */
    suspend operator fun invoke(email: String, password: String): AppResult<UserProfile> =
        authRepository.login(email, password)
            .onSuccess { sessionRepository.saveUserId(it.id) }
}