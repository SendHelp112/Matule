package com.example.matule.data.repository

import com.example.matule.data.remote.toAppResult
import com.example.matule.data.remote.toCreate
import com.example.matule.data.remote.toDomain
import com.example.matule.domain.model.AppResult
import com.example.matule.domain.model.NewProject
import com.example.matule.domain.model.Project
import com.example.matule.domain.repository.ProjectRepository
import com.example.network.service.FileUrlProvider
import com.example.network.service.ProjectService

/**
 * Реализация [ProjectRepository] поверх сетевой библиотеки.
 *
 * @property projectService Сервис проектов.
 * @property fileUrlProvider Сборщик ссылок на фото.
 * @property currentUserId Возвращает идентификатор текущего пользователя или null.
 */
class ProjectRepositoryImpl(
    private val projectService: ProjectService,
    private val fileUrlProvider: FileUrlProvider,
    private val currentUserId: () -> String?
) : ProjectRepository {

    override suspend fun getProjects(): AppResult<List<Project>> =
        projectService.getProjects().toAppResult { response ->
            response.items.map { it.toDomain(fileUrlProvider) }
        }
    override suspend fun getProject(id: String): AppResult<Project> =
        projectService.getProject(id).toAppResult { it.toDomain(fileUrlProvider) }

    override suspend fun createProject(project: NewProject): AppResult<Project> =
        withUser(currentUserId()) { userId ->
            projectService.createProject(project.toCreate(userId))
                .toAppResult { it.toDomain(fileUrlProvider) }
        }
}