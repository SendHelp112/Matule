package com.example.matule.domain.usecase

import com.example.matule.domain.model.StartDestination
import com.example.matule.domain.repository.PinRepository
import com.example.matule.domain.repository.SessionRepository

/**
 * Определяет, какой экран открыть после заставки.
 *
 * @property sessionRepository Данные сессии (авторизован ли пользователь).
 * @property pinRepository Хранилище PIN-кода (создан ли он).
 */
class GetStartDestinationUseCase(
    private val sessionRepository: SessionRepository,
    private val pinRepository: PinRepository
) {
    /** @return Экран, с которого нужно начать. */
    operator fun invoke(): StartDestination = when {
        !sessionRepository.isLoggedIn() -> StartDestination.LOGIN
        pinRepository.hasPin() -> StartDestination.PIN_ENTER
        else -> StartDestination.PIN_CREATE
    }
}