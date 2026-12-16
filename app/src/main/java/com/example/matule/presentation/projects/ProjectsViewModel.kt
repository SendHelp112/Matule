package com.example.matule.presentation.projects

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.matule.domain.model.AppError
import com.example.matule.domain.model.Project
import com.example.matule.domain.model.onFailure
import com.example.matule.domain.model.onSuccess
import com.example.matule.domain.usecase.GetProjectsUseCase
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * Состояние экрана «Список проектов».
 *
 * @param projects проекты пользователя, новые сверху.
 * @param isLoading true, пока идёт первая загрузка.
 */
data class ProjectsUiState(
    val projects: List<Project> = emptyList(),
    val isLoading: Boolean = true
)

/** Одноразовые события экрана «Список проектов». */
sealed interface ProjectsEvent {
    /**
     * Нужно показать уведомление об ошибке.
     *
     * @param error ошибка, которую показать пользователю.
     */
    data class ShowError(val error: AppError) : ProjectsEvent
}

/**
 * Логика экрана «Список проектов»: загрузка проектов пользователя.
 * Загрузка запускается экраном при каждом появлении (в том числе при возврате с создания проекта).
 *
 * @param getProjects сценарий получения проектов.
 */
class ProjectsViewModel(
    private val getProjects: GetProjectsUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(ProjectsUiState())

    /** Текущее состояние экрана. */
    val state: StateFlow<ProjectsUiState> = _state.asStateFlow()

    private val _events = Channel<ProjectsEvent>(Channel.BUFFERED)

    /** Одноразовые события (ошибки). */
    val events: Flow<ProjectsEvent> = _events.receiveAsFlow()

    /** Загружает проекты с сервера; новые (с более поздней датой начала) показываются сверху. */
    fun refresh() {
        viewModelScope.launch {
            getProjects()
                .onSuccess { list ->
                    _state.update { it.copy(projects = list.sortedByDescending { p -> p.startDate }) }
                }
                .onFailure { error -> _events.send(ProjectsEvent.ShowError(error)) }
            _state.update { it.copy(isLoading = false) }
        }
    }
}