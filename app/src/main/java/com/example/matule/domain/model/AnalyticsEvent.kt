package com.example.matule.domain.model

/**
 * Поле формы «Создание проекта», заполнение которого отслеживает аналитика.
 *
 * @param key короткое имя поля: из него составляется название события.
 */
enum class ProjectField(val key: String) {
    TYPE("type"),
    TITLE("title"),
    START_DATE("start_date"),
    END_DATE("end_date"),
    AUDIENCE("audience"),
    SOURCE("source"),
    CATEGORY("category"),
    PHOTO("photo")
}

/**
 * Событие аналитики. Значения полей формы сюда не передаются: нам важно само действие,
 * а не то, что ввёл пользователь.
 *
 * @param name название события в отчётах.
 * @param params дополнительные параметры события.
 */
sealed class AnalyticsEvent(
    val name: String,
    val params: Map<String, String> = emptyMap()
) {
    /**
     * Пользователь заполнил поле формы создания проекта.
     *
     * @param field какое поле заполнено.
     */
    class ProjectFieldFilled(field: ProjectField) :
        AnalyticsEvent("project_create_${field.key}")

    /**
     * Пользователь нажал «Подтвердить».
     *
     * @param isValid true, если все поля заполнены верно и проект уходит на сервер.
     */
    class ProjectSubmitted(isValid: Boolean) :
        AnalyticsEvent("project_create_submit", mapOf("valid" to isValid.toString()))
}
