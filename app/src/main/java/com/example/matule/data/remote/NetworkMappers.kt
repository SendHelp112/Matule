package com.example.matule.data.remote

import com.example.matule.domain.model.AppError
import com.example.matule.domain.model.AppResult
import com.example.matule.domain.model.Gender
import com.example.matule.domain.model.RegistrationData
import com.example.matule.domain.model.UserProfile
import com.example.network.model.UserCreate
import com.example.network.result.NetworkError
import com.example.network.result.NetworkResult
import java.time.LocalDate
import com.example.network.model.Gender as NetworkGender
import com.example.network.model.User as NetworkUser

/** Преобразует ошибку сетевой библиотеки в ошибку слоя DOMAIN. */
internal fun NetworkError.toAppError(): AppError = when (this) {
    NetworkError.NoConnection -> AppError.NoConnection
    NetworkError.Timeout -> AppError.Timeout
    is NetworkError.Unauthorized -> AppError.Unauthorized(message)
    is NetworkError.NotFound -> AppError.NotFound(message)
    is NetworkError.Server -> AppError.Server(code, message, fieldErrors)
    is NetworkError.Parsing -> AppError.Unknown(message)
    is NetworkError.Unknown -> AppError.Unknown(message)
}

/**
 * Преобразует результат сетевой библиотеки в [AppResult].
 *
 * @param transform Преобразование данных сетевой модели в доменную.
 */
internal inline fun <T, R> NetworkResult<T>.toAppResult(transform: (T) -> R): AppResult<R> =
    when (this) {
        is NetworkResult.Success -> AppResult.Success(transform(data))
        is NetworkResult.Failure -> AppResult.Failure(error.toAppError())
    }

/** Преобразует пользователя из ответа сервера в профиль слоя DOMAIN. */
internal fun NetworkUser.toDomain(): UserProfile = UserProfile(
    id = id,
    email = email,
    firstName = firstName,
    middleName = middleName,
    lastName = lastName,
    birthDate = parseServerDate(birthDate),
    gender = gender.toDomain()
)

/** Преобразует данные регистрации в запрос на создание пользователя. */
internal fun RegistrationData.toUserCreate(): UserCreate = UserCreate(
    email = email,
    password = password,
    passwordConfirm = password,
    firstName = firstName,
    middleName = middleName,
    lastName = lastName,
    birthDate = "$birthDate 00:00:00.000Z",
    gender = gender.toNetwork()
)

/** Дата с сервера приходит как `1991-02-28 00:00:00.000Z`: берём первые 10 символов. */
internal fun parseServerDate(value: String): LocalDate =
    runCatching { LocalDate.parse(value.take(10)) }.getOrDefault(LocalDate.EPOCH)

private fun NetworkGender.toDomain(): Gender = when (this) {
    NetworkGender.MALE -> Gender.MALE
    NetworkGender.FEMALE -> Gender.FEMALE
}

private fun Gender.toNetwork(): NetworkGender = when (this) {
    Gender.MALE -> NetworkGender.MALE
    Gender.FEMALE -> NetworkGender.FEMALE
}