package com.example.matule.presentation.projectdetails

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.matule.domain.model.AppError
import com.example.matule.domain.model.Project
import com.example.matule.domain.model.onFailure
import com.example.matule.domain.model.onSuccess
import com.example.matule.domain.usecase.GetProjectUseCase
import com.example.matule.domain.usecase.TrackProjectActivityUseCase
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Не чаще чем раз в столько миллисекунд касания экрана сбрасывают таймер напоминания. */
private const val ACTIVITY_THROTTLE_MS = 15_000L

/**
 * Состояние экрана «Проект».
 *
 * @param project загруженный проект; null, пока он не загружен.
 * @param isLoading true, пока идёт загрузка.
 */
data class ProjectDetailsUiState(
    val project: Project? = null,
    val isLoading: Boolean = true
)

/** Одноразовые события экрана «Проект». */
sealed interface ProjectDetailsEvent {
    /**
     * Нужно показать уведомление об ошибке.
     *
     * @param error ошибка, которую показать пользователю.
     */
    data class ShowError(val error: AppError) : ProjectDetailsEvent
}

/**
 * Логика экрана «Проект»: загрузка проекта и учёт активности пользователя в нём
 * (от неё зависит напоминание через 3 минуты).
 *
 * @param projectId идентификатор открытого проекта.
 * @param getProject сценарий получения проекта.
 * @param trackProjectActivity сценарий учёта активности в проекте.
 */
class ProjectDetailsViewModel(
    private val projectId: String,
    private val getProject: GetProjectUseCase,
    private val trackProjectActivity: TrackProjectActivityUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(ProjectDetailsUiState())

    /** Текущее состояние экрана. */
    val state: StateFlow<ProjectDetailsUiState> = _state.asStateFlow()

    private val _events = Channel<ProjectDetailsEvent>(Channel.BUFFERED)

    /** Одноразовые события (ошибки). */
    val events: Flow<ProjectDetailsEvent> = _events.receiveAsFlow()

    private var lastTrackedAt = 0L

    init {
        load()
    }

    /** Загружает проект (также вызывается кнопкой «Повторить»). */
    fun load() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true) }
            getProject(projectId)
                .onSuccess { project ->
                    _state.update { it.copy(project = project) }
                    track(project)
                }
                .onFailure { error -> _events.send(ProjectDetailsEvent.ShowError(error)) }
            _state.update { it.copy(isLoading = false) }
        }
    }

    /** Пользователь коснулся экрана: если прошло достаточно времени, перезапускаем таймер напоминания. */
    fun onUserActivity() {
        val project = _state.value.project ?: return
        if (System.currentTimeMillis() - lastTrackedAt >= ACTIVITY_THROTTLE_MS) track(project)
    }

    /** Запоминает время и перезапускает таймер напоминания. */
    private fun track(project: Project) {
        lastTrackedAt = System.currentTimeMillis()
        trackProjectActivity(project)
    }
}