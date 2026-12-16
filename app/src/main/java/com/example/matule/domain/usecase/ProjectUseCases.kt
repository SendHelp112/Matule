package com.example.matule.domain.usecase

import com.example.matule.domain.model.AppResult
import com.example.matule.domain.model.NewProject
import com.example.matule.domain.model.Project
import com.example.matule.domain.repository.ProjectRepository

/**
 * Получение списка проектов.
 *
 * @param repository проекты пользователя.
 */
class GetProjectsUseCase(private val repository: ProjectRepository) {
    /** Возвращает проекты пользователя. */
    suspend operator fun invoke(): AppResult<List<Project>> = repository.getProjects()
}

/**
 * Создание проекта.
 *
 * @param repository проекты пользователя.
 */
class CreateProjectUseCase(private val repository: ProjectRepository) {
    /** Создаёт проект [project] и возвращает его с данными сервера. */
    suspend operator fun invoke(project: NewProject): AppResult<Project> =
        repository.createProject(project)
}

/**
 * Получение одного проекта.
 *
 * @param repository проекты пользователя.
 */
class GetProjectUseCase(private val repository: ProjectRepository) {
    /** Возвращает проект с идентификатором [id]. */
    suspend operator fun invoke(id: String): AppResult<Project> = repository.getProject(id)
}