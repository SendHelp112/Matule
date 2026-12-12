package com.example.matule.domain.usecase

import com.example.matule.domain.repository.PinRepository

/**
 * Создание PIN-кода для входа в приложение.
 *
 * @property pinRepository Хранилище PIN-кода.
 */
class CreatePinUseCase(
    private val pinRepository: PinRepository
) {
    /**
     * @param pin Новый PIN-код.
     */
    operator fun invoke(pin: String) = pinRepository.savePin(pin)
}