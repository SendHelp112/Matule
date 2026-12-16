package com.example.matule.domain.model

import java.time.LocalDate

/**
 * Проект пользователя.
 *
 * @param id идентификатор проекта.
 * @param type тип проекта, например «Свитер».
 * @param title название проекта.
 * @param startDate дата начала.
 * @param endDate дата окончания.
 * @param audience кому предназначено, например «Детям».
 * @param source ссылка на источник описания.
 * @param category категория, например «Одежда».
 * @param imageUrl готовая ссылка на фото; null, если фото нет.
 */
data class Project(
    val id: String,
    val type: String,
    val title: String,
    val startDate: LocalDate,
    val endDate: LocalDate,
    val audience: String,
    val source: String,
    val category: String,
    val imageUrl: String?
)