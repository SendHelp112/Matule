package com.example.matule.presentation.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.matule.domain.model.AppError
import com.example.matule.domain.model.AppResult
import com.example.matule.domain.repository.SettingsRepository
import com.example.matule.domain.usecase.GetProfileUseCase
import com.example.matule.domain.usecase.LogoutUseCase
import com.example.matule.presentation.common.toUserMessage
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import com.example.matule.domain.usecase.CancelRemindersUseCase

/**
 * Состояние экрана «Профиль».
 *
 * @property isLoading `true`, пока профиль загружается.
 * @property firstName Имя пользователя.
 * @property email Почта пользователя.
 * @property notificationsEnabled Включены ли уведомления.
 * @property loadFailed `true`, если профиль загрузить не удалось (тогда показывается кнопка «Повторить»).
 * @property errorMessage Текст уведомления; `null`, если уведомления нет.
 */
data class ProfileUiState(
    val isLoading: Boolean = true,
    val firstName: String = "",
    val email: String = "",
    val notificationsEnabled: Boolean = true,
    val loadFailed: Boolean = false,
    val errorMessage: String? = null
)

/** Одноразовые события экрана «Профиль». */
sealed interface ProfileEvent {
    /** Пользователь вышел из аккаунта (сам или из-за истёкшей сессии): нужно открыть экран входа. */
    data object LoggedOut : ProfileEvent
}

/**
 * ViewModel экрана «Профиль».
 *
 * @property getProfileUseCase Сценарий загрузки профиля.
 * @property logoutUseCase Сценарий выхода из аккаунта.
 * @property settingsRepository Настройки приложения.
 * @property cancelReminders Сценарий отмены напоминаний.
 */
class ProfileViewModel(
    private val getProfileUseCase: GetProfileUseCase,
    private val logoutUseCase: LogoutUseCase,
    private val settingsRepository: SettingsRepository,
    private val cancelReminders: CancelRemindersUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(
        ProfileUiState(notificationsEnabled = settingsRepository.areNotificationsEnabled())
    )

    /** Текущее состояние экрана. */
    val state: StateFlow<ProfileUiState> = _state.asStateFlow()

    private val _events = Channel<ProfileEvent>(Channel.BUFFERED)

    /** Одноразовые события (например, переход на экран входа). */
    val events: Flow<ProfileEvent> = _events.receiveAsFlow()

    init {
        loadProfile()
    }

    /** Загружает профиль с сервера (также вызывается кнопкой «Повторить»). */
    fun loadProfile() {
        _state.update { it.copy(isLoading = true, loadFailed = false) }
        viewModelScope.launch {
            when (val result = getProfileUseCase()) {
                is AppResult.Success -> _state.update {
                    it.copy(
                        isLoading = false,
                        firstName = result.data.firstName,
                        email = result.data.email
                    )
                }
                is AppResult.Failure -> onLoadFailed(result.error)
            }
        }
    }

    /**
     * Пользователь переключил тумблер «Уведомления».
     *
     * @param enabled Новое состояние тумблера.
     */
    fun onNotificationsChange(enabled: Boolean) {
        if (!enabled) cancelReminders()
        settingsRepository.setNotificationsEnabled(enabled)
        _state.update { it.copy(notificationsEnabled = enabled) }
    }

    /** Нажата кнопка «Выход». */
    fun onLogoutClick() = logout()

    /**
     * Показывает уведомление о том, что раздел ещё не готов.
     *
     * @param message Текст уведомления.
     */
    fun onComingSoon(message: String) = _state.update { it.copy(errorMessage = message) }

    /** Пользователь закрыл уведомление (или оно скрылось по таймеру). */
    fun onErrorDismiss() = _state.update { it.copy(errorMessage = null) }

    /** Обрабатывает ошибку загрузки: при истёкшей сессии выходит из аккаунта, иначе показывает ошибку. */
    private fun onLoadFailed(error: AppError) {
        if (error is AppError.Unauthorized || error is AppError.NotFound) {
            logout()
        } else {
            _state.update {
                it.copy(isLoading = false, loadFailed = true, errorMessage = error.toUserMessage())
            }
        }
    }

    /** Удаляет данные сессии на устройстве и просит экран открыть вход. */
    private fun logout() {
        cancelReminders()
        logoutUseCase()
        _events.trySend(ProfileEvent.LoggedOut)
    }
}