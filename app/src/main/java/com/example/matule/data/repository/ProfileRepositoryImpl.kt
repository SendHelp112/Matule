package com.example.matule.data.repository

import com.example.matule.data.remote.toAppResult
import com.example.matule.data.remote.toDomain
import com.example.matule.domain.model.AppResult
import com.example.matule.domain.model.UserProfile
import com.example.matule.domain.repository.ProfileRepository
import com.example.network.service.UserService

/**
 * Реализация [ProfileRepository] поверх сетевой библиотеки.
 *
 * @property userService Сервис профиля сетевой библиотеки.
 */
class ProfileRepositoryImpl(
    private val userService: UserService
) : ProfileRepository {

    override suspend fun getProfile(userId: String): AppResult<UserProfile> =
        userService.getProfile(userId).toAppResult { it.toDomain() }
}