package com.example.matule.domain.model

import java.time.LocalDate

/** Фото для проекта: файл, выбранный в галерее или снятый камерой. */
class ProjectPhoto(
    /** Имя файла, например «photo.jpg». */
    val fileName: String,
    /** Тип содержимого, например «image/jpeg». */
    val mimeType: String,
    /** Байты изображения. */
    val bytes: ByteArray
)

/**
 * Данные нового проекта, введённые на экране создания.
 *
 * @param type тип проекта.
 * @param title название проекта.
 * @param startDate дата начала.
 * @param endDate дата окончания.
 * @param audience кому предназначено.
 * @param source ссылка на источник описания.
 * @param category категория.
 * @param photo фото проекта.
 */
class NewProject(
    val type: ProjectType,
    val title: String,
    val startDate: LocalDate,
    val endDate: LocalDate,
    val audience: ProjectAudience,
    val source: String,
    val category: ProjectCategory,
    val photo: ProjectPhoto
)