package com.example.matule.presentation.projectcreate

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.matule.domain.model.AnalyticsEvent
import com.example.matule.domain.model.AppError
import com.example.matule.domain.model.NewProject
import com.example.matule.domain.model.ProjectAudience
import com.example.matule.domain.model.ProjectCategory
import com.example.matule.domain.model.ProjectField
import com.example.matule.domain.model.ProjectPhoto
import com.example.matule.domain.model.ProjectType
import com.example.matule.domain.model.onFailure
import com.example.matule.domain.model.onSuccess
import com.example.matule.domain.service.AnalyticsTracker
import com.example.matule.domain.usecase.CreateProjectUseCase
import com.example.matule.domain.validation.ProjectValidator
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Сколько цифр в полностью введённой дате `ддммгггг`. */
private const val DATE_DIGITS = 8

/**
 * Состояние экрана «Создание проекта». Все поля обязательны.
 *
 * @param type выбранный тип проекта; null, если не выбран.
 * @param title название проекта.
 * @param startDate дата начала: только цифры `ддммгггг` (маска добавляет точки при показе).
 * @param endDate дата окончания: только цифры `ддммгггг`.
 * @param audience для кого проект; null, если не выбрано.
 * @param source ссылка на источник описания.
 * @param category категория проекта; null, если не выбрана.
 * @param photo выбранное фото; null, если фото нет.
 * @param showErrors true после первой попытки отправки: тогда под полями показываются ошибки.
 * @param isSubmitting true, пока проект отправляется на сервер.
 */
data class ProjectCreateUiState(
    val type: ProjectType? = null,
    val title: String = "",
    val startDate: String = "",
    val endDate: String = "",
    val audience: ProjectAudience? = null,
    val source: String = "",
    val category: ProjectCategory? = null,
    val photo: ProjectPhoto? = null,
    val showErrors: Boolean = false,
    val isSubmitting: Boolean = false
) {
    /** Ошибка поля «Название» или null, если поле заполнено. */
    val titleError: String? get() = if (title.isBlank()) "Введите название" else null

    /** Ошибка поля «Дата начала» или null. */
    val startDateError: String?
        get() = if (ProjectValidator.parseDate(startDate) == null) "Введите дату полностью" else null

    /** Ошибка поля «Дата окончания» или null (в том числе, если она раньше даты начала). */
    val endDateError: String?
        get() {
            val end = ProjectValidator.parseDate(endDate) ?: return "Введите дату полностью"
            val start = ProjectValidator.parseDate(startDate)
            return if (start != null && end.isBefore(start)) "Раньше даты начала" else null
        }

    /** Ошибка поля «Источник описания» или null. */
    val sourceError: String?
        get() = if (ProjectValidator.normalizeUrl(source) == null) "Введите корректную ссылку" else null

    /** Собирает данные для отправки или возвращает null, если какое-то поле не заполнено. */
    fun toNewProject(): NewProject? {
        if (titleError != null || startDateError != null || endDateError != null ||
            sourceError != null
        ) return null
        return NewProject(
            type = type ?: return null,
            title = title,
            startDate = ProjectValidator.parseDate(startDate) ?: return null,
            endDate = ProjectValidator.parseDate(endDate) ?: return null,
            audience = audience ?: return null,
            source = ProjectValidator.normalizeUrl(source) ?: return null,
            category = category ?: return null,
            photo = photo ?: return null
        )
    }
}

/** Одноразовые события экрана «Создание проекта». */
sealed interface ProjectCreateEvent {
    /** Проект создан: нужно вернуться к списку. */
    data object Created : ProjectCreateEvent

    /**
     * Нужно показать уведомление об ошибке.
     *
     * @param error ошибка, которую показать пользователю.
     */
    data class ShowError(val error: AppError) : ProjectCreateEvent
}

/**
 * Логика экрана «Создание проекта»: хранение полей формы, проверка и отправка.
 *
 * @param createProject сценарий создания проекта.
 * @param analytics отправка событий аналитики.
 */
class ProjectCreateViewModel(
    private val createProject: CreateProjectUseCase,
    private val analytics: AnalyticsTracker
) : ViewModel() {

    private val _state = MutableStateFlow(ProjectCreateUiState())

    /** Текущее состояние экрана. */
    val state: StateFlow<ProjectCreateUiState> = _state.asStateFlow()

    private val _events = Channel<ProjectCreateEvent>(Channel.BUFFERED)

    /** Одноразовые события (успех, ошибки). */
    val events: Flow<ProjectCreateEvent> = _events.receiveAsFlow()

    /** Поля, о заполнении которых уже сообщили: каждое поле отправляется один раз за открытие экрана. */
    private val reportedFields = mutableSetOf<ProjectField>()

    /**
     * Сообщает аналитике, что поле заполнено. Повторные вызовы для того же поля игнорируются,
     * чтобы каждое нажатие клавиши не превращалось в событие.
     *
     * @param field поле формы.
     * @param isFilled true, если поле сейчас заполнено.
     */
    private fun reportFilled(field: ProjectField, isFilled: Boolean) {
        if (isFilled && reportedFields.add(field)) {
            analytics.track(AnalyticsEvent.ProjectFieldFilled(field))
        }
    }

    /** Выбран тип проекта. */
    fun onTypeChange(value: ProjectType) {
        _state.update { it.copy(type = value) }
        reportFilled(ProjectField.TYPE, true)
    }

    /** Изменено название проекта. */
    fun onTitleChange(value: String) {
        _state.update { it.copy(title = value) }
        reportFilled(ProjectField.TITLE, value.isNotBlank())
    }

    /** Изменена дата начала; всё, кроме цифр, отбрасывается, длина ограничивается восемью. */
    fun onStartDateChange(value: String) {
        val digits = value.filter(Char::isDigit).take(8)
        _state.update { it.copy(startDate = digits) }
        reportFilled(ProjectField.START_DATE, digits.length == DATE_DIGITS)
    }

    /** Изменена дата окончания; всё, кроме цифр, отбрасывается, длина ограничивается восемью. */
    fun onEndDateChange(value: String) {
        val digits = value.filter(Char::isDigit).take(8)
        _state.update { it.copy(endDate = digits) }
        reportFilled(ProjectField.END_DATE, digits.length == DATE_DIGITS)
    }

    /** Выбрана аудитория проекта («Кому»). */
    fun onAudienceChange(value: ProjectAudience) {
        _state.update { it.copy(audience = value) }
        reportFilled(ProjectField.AUDIENCE, true)
    }

    /** Изменён источник описания. */
    fun onSourceChange(value: String) {
        _state.update { it.copy(source = value) }
        reportFilled(ProjectField.SOURCE, value.isNotBlank())
    }

    /** Выбрана категория проекта. */
    fun onCategoryChange(value: ProjectCategory) {
        _state.update { it.copy(category = value) }
        reportFilled(ProjectField.CATEGORY, true)
    }

    /** Выбрано фото (из галереи или с камеры). */
    fun onPhotoSelected(value: ProjectPhoto) {
        _state.update { it.copy(photo = value) }
        reportFilled(ProjectField.PHOTO, true)
    }

    /**
     * Кнопка «Подтвердить»: если все поля заполнены верно, отправляет проект на сервер,
     * иначе включает показ ошибок под полями.
     */
    fun onSubmit() {
        val current = _state.value
        if (current.isSubmitting) return
        val project = current.toNewProject()
        analytics.track(AnalyticsEvent.ProjectSubmitted(isValid = project != null))
        if (project == null) {
            _state.update { it.copy(showErrors = true) }
            return
        }
        viewModelScope.launch {
            _state.update { it.copy(isSubmitting = true) }
            createProject(project)
                .onSuccess { _events.send(ProjectCreateEvent.Created) }
                .onFailure { error -> _events.send(ProjectCreateEvent.ShowError(error)) }
            _state.update { it.copy(isSubmitting = false) }
        }
    }
}