package com.example.matule.domain.usecase

import com.example.matule.domain.repository.PinRepository

/**
 * Проверка PIN-кода, введённого при входе в приложение.
 *
 * @property pinRepository Хранилище PIN-кода.
 */
class VerifyPinUseCase(
    private val pinRepository: PinRepository
) {
    /**
     * @param pin Введённый PIN-код.
     * @return `true`, если код верный.
     */
    operator fun invoke(pin: String): Boolean = pinRepository.verifyPin(pin)
}