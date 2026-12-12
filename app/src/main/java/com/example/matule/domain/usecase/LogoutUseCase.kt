package com.example.matule.domain.usecase

import com.example.matule.domain.repository.AuthRepository
import com.example.matule.domain.repository.PinRepository
import com.example.matule.domain.repository.ScreenStateRepository
import com.example.matule.domain.repository.SessionRepository

/**
 * Выход из аккаунта: удаляет токен, данные сессии, PIN-код и запомненный экран.
 *
 * @property authRepository Репозиторий авторизации.
 * @property sessionRepository Хранилище данных сессии.
 * @property pinRepository Хранилище PIN-кода.
 * @property screenStateRepository Хранилище последнего экрана.
 */
class LogoutUseCase(
    private val authRepository: AuthRepository,
    private val sessionRepository: SessionRepository,
    private val pinRepository: PinRepository,
    private val screenStateRepository: ScreenStateRepository
) {
    /** Выполняет выход. */
    operator fun invoke() {
        authRepository.logout()
        sessionRepository.clear()
        pinRepository.clear()
        screenStateRepository.clear()
    }
}