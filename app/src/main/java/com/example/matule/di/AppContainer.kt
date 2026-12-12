package com.example.matule.di

import android.content.Context
import android.content.pm.ApplicationInfo
import com.example.matule.data.local.AppPreferences
import com.example.matule.data.local.PreferencesTokenProvider
import com.example.matule.data.repository.AuthRepositoryImpl
import com.example.matule.data.repository.PinRepositoryImpl
import com.example.matule.data.repository.ProfileRepositoryImpl
import com.example.matule.data.repository.ScreenStateRepositoryImpl
import com.example.matule.data.repository.SessionRepositoryImpl
import com.example.matule.domain.repository.AuthRepository
import com.example.matule.domain.repository.PinRepository
import com.example.matule.domain.repository.ProfileRepository
import com.example.matule.domain.repository.ScreenStateRepository
import com.example.matule.domain.repository.SessionRepository
import com.example.matule.domain.usecase.GetProfileUseCase
import com.example.matule.domain.usecase.LoginUseCase
import com.example.matule.domain.usecase.LogoutUseCase
import com.example.matule.domain.usecase.RegisterUseCase
import com.example.network.MatuleNetwork
import com.example.matule.domain.usecase.GetStartDestinationUseCase
import com.example.matule.data.repository.RegistrationDraftRepositoryImpl
import com.example.matule.domain.repository.RegistrationDraftRepository
import com.example.matule.domain.usecase.CreatePinUseCase
import com.example.matule.domain.usecase.VerifyPinUseCase
import com.example.matule.data.repository.SettingsRepositoryImpl
import com.example.matule.domain.repository.SettingsRepository

/**
 * Адрес сервера. `127.0.0.1` работает в эмуляторе при включённом пробросе порта
 * (`adb reverse tcp:8090 tcp:8090`).
 */
private const val BASE_URL = "http://127.0.0.1:8090"

/**
 * Контейнер зависимостей: создаёт все объекты приложения и хранит их в одном экземпляре.
 *
 * @param context Контекст приложения.
 */
class AppContainer(context: Context) {

    private val appContext = context.applicationContext
    private val preferences = AppPreferences(appContext)
    private val tokenProvider = PreferencesTokenProvider(preferences)

    private val network = MatuleNetwork(
        baseUrl = BASE_URL,
        tokenProvider = tokenProvider,
        isDebug = (appContext.applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE) != 0
    )

    /** Данные сессии. */
    val sessionRepository: SessionRepository = SessionRepositoryImpl(preferences, tokenProvider)

    /** PIN-код. */
    val pinRepository: PinRepository = PinRepositoryImpl(preferences)

    /** Последний открытый экран. */
    val screenStateRepository: ScreenStateRepository = ScreenStateRepositoryImpl(preferences)

    private val authRepository: AuthRepository = AuthRepositoryImpl(network.auth)
    private val profileRepository: ProfileRepository = ProfileRepositoryImpl(network.users)

    /** Сценарий входа. */
    val loginUseCase = LoginUseCase(authRepository, sessionRepository)

    /** Сценарий регистрации. */
    val registerUseCase = RegisterUseCase(authRepository, sessionRepository)

    /** Сценарий выхода. */
    val logoutUseCase = LogoutUseCase(
        authRepository, sessionRepository, pinRepository, screenStateRepository
    )

    /** Сценарий загрузки профиля. */
    val getProfileUseCase = GetProfileUseCase(profileRepository, sessionRepository)

    /** Сценарий выбора стартового экрана. */
    val getStartDestinationUseCase = GetStartDestinationUseCase(sessionRepository, pinRepository)

    /** Черновик регистрации (данные экрана «Создание профиля»). */
    val registrationDraftRepository: RegistrationDraftRepository =
        RegistrationDraftRepositoryImpl(preferences)

    /** Сценарий создания PIN-кода. */
    val createPinUseCase = CreatePinUseCase(pinRepository)

    /** Сценарий проверки PIN-кода. */
    val verifyPinUseCase = VerifyPinUseCase(pinRepository)

    /** Настройки приложения (например, уведомления). */
    val settingsRepository: SettingsRepository = SettingsRepositoryImpl(preferences)

}