package com.example.matule.domain.usecase

import com.example.matule.domain.model.AppError
import com.example.matule.domain.model.AppResult
import com.example.matule.domain.model.UserProfile
import com.example.matule.domain.repository.ProfileRepository
import com.example.matule.domain.repository.SessionRepository

/**
 * Загрузка профиля текущего пользователя.
 *
 * @property profileRepository Репозиторий профиля.
 * @property sessionRepository Хранилище данных сессии (откуда берётся идентификатор).
 */
class GetProfileUseCase(
    private val profileRepository: ProfileRepository,
    private val sessionRepository: SessionRepository
) {
    /** @return Профиль текущего пользователя либо ошибка. */
    suspend operator fun invoke(): AppResult<UserProfile> {
        val userId = sessionRepository.getUserId()
            ?: return AppResult.Failure(AppError.Unauthorized("Войдите в аккаунт"))
        return profileRepository.getProfile(userId)
    }
}