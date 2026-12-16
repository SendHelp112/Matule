package com.example.matule.presentation.projects

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import com.example.matule.domain.model.Project
import com.example.matule.presentation.common.ErrorSnackBar
import com.example.matule.presentation.common.toElapsedText
import com.example.matule.presentation.common.toUserMessage
import com.example.uikit.components.AppHeader
import com.example.uikit.components.AppProjectCard
import com.example.uikit.components.addAll
import com.example.uikit.ui.accent
import com.example.uikit.ui.description
import com.example.uikit.ui.spacing12
import com.example.uikit.ui.spacing16
import com.example.uikit.ui.spacing20
import com.example.uikit.ui.textRegular

/**
 * Экран «Список проектов».
 *
 * @param viewModel ViewModel экрана.
 * @param onCreateClick вызывается при нажатии на «+» (открывает создание проекта).
 * @param onOpenProject вызывается при нажатии на «Открыть», получает идентификатор проекта.
 * @param modifier модификатор для внешних настроек.
 */
@Composable
fun ProjectsScreen(
    viewModel: ProjectsViewModel,
    onCreateClick: () -> Unit,
    onOpenProject: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val state by viewModel.state.collectAsState()
    var notice by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            when (event) {
                is ProjectsEvent.ShowError -> notice = event.error.toUserMessage()
            }
        }
    }

    // Срабатывает и при первом открытии, и при возврате с экрана создания проекта.
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { viewModel.refresh() }

    ProjectsContent(
        projects = state.projects,
        isLoading = state.isLoading,
        notice = notice,
        onCreateClick = onCreateClick,
        onOpenClick = { onOpenProject(it.id) },
        onNoticeDismiss = { notice = null },
        modifier = modifier
    )
}

/**
 * Внешний вид экрана «Список проектов».
 *
 * @param projects проекты для показа.
 * @param isLoading true, пока идёт первая загрузка.
 * @param notice текст уведомления; null, если уведомления нет.
 * @param onCreateClick вызывается при нажатии на «+».
 * @param onOpenClick вызывается при нажатии на «Открыть» в карточке проекта.
 * @param onNoticeDismiss вызывается, когда уведомление нужно убрать.
 * @param modifier модификатор для внешних настроек.
 */
@Composable
private fun ProjectsContent(
    projects: List<Project>,
    isLoading: Boolean,
    notice: String?,
    onCreateClick: () -> Unit,
    onOpenClick: (Project) -> Unit,
    onNoticeDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier.fillMaxSize().background(Color.White)) {
        Column(modifier = Modifier.fillMaxSize().statusBarsPadding()) {
            AppHeader(
                title = "Проекты",
                centered = true,
                actionIcon = addAll,
                onAction = onCreateClick,
                modifier = Modifier.padding(
                    start = spacing20,
                    end = spacing20,
                    top = spacing16,
                    bottom = spacing20
                )
            )

            Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                when {
                    projects.isNotEmpty() -> LazyColumn(
                        contentPadding = PaddingValues(horizontal = spacing20, vertical = spacing12),
                        verticalArrangement = Arrangement.spacedBy(spacing12)
                    ) {
                        items(projects, key = { it.id }) { project ->
                            AppProjectCard(
                                title = project.title,
                                subtitle = project.startDate.toElapsedText(),
                                onOpen = { onOpenClick(project) }
                            )
                        }
                    }
                    isLoading -> CircularProgressIndicator(
                        color = accent,
                        modifier = Modifier.align(Alignment.Center)
                    )
                    else -> Text(
                        text = "Проектов пока нет.\nНажмите «+», чтобы создать первый",
                        style = textRegular,
                        color = description,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.align(Alignment.Center).padding(horizontal = spacing20)
                    )
                }
            }
        }

        ErrorSnackBar(
            message = notice,
            onDismiss = onNoticeDismiss,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .systemBarsPadding()
        )
    }
}