package com.example.matule.domain.repository

import com.example.matule.domain.model.AppResult
import com.example.matule.domain.model.NewProject
import com.example.matule.domain.model.Project

/** Проекты текущего пользователя. */
interface ProjectRepository {

    /** Возвращает проекты пользователя, новые сверху. */
    suspend fun getProjects(): AppResult<List<Project>>

    /**
     * Создаёт проект вместе с фото.
     *
     * @param project данные нового проекта.
     */
    suspend fun createProject(project: NewProject): AppResult<Project>
}