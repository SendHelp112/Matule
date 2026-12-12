package com.example.matule.data.repository

import com.example.matule.data.remote.toAppError
import com.example.matule.data.remote.toAppResult
import com.example.matule.data.remote.toDomain
import com.example.matule.data.remote.toUserCreate
import com.example.matule.domain.model.AppResult
import com.example.matule.domain.model.RegistrationData
import com.example.matule.domain.model.UserProfile
import com.example.matule.domain.repository.AuthRepository
import com.example.network.result.NetworkResult
import com.example.network.service.AuthService

/**
 * Реализация [AuthRepository] поверх сетевой библиотеки.
 *
 * @property authService Сервис авторизации сетевой библиотеки (интерфейс, а не конкретный класс).
 */
class AuthRepositoryImpl(
    private val authService: AuthService
) : AuthRepository {

    override suspend fun login(email: String, password: String): AppResult<UserProfile> =
        authService.login(email, password).toAppResult { it.record.toDomain() }

    override suspend fun register(data: RegistrationData): AppResult<UserProfile> {
        val created = authService.register(data.toUserCreate())
        if (created is NetworkResult.Failure) return AppResult.Failure(created.error.toAppError())
        return login(data.email, data.password)
    }

    override fun logout() = authService.logout()
}