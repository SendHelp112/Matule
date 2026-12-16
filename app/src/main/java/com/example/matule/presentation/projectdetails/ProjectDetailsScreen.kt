package com.example.matule.presentation.projectdetails

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalUriHandler
import coil3.compose.AsyncImage
import com.example.matule.domain.model.Project
import com.example.matule.presentation.common.ErrorSnackBar
import com.example.matule.presentation.common.toDisplayText
import com.example.matule.presentation.common.toUserMessage
import com.example.uikit.components.AppButton
import com.example.uikit.components.AppButtonSize
import com.example.uikit.components.AppButtonStyle
import com.example.uikit.components.AppHeader
import com.example.uikit.ui.accent
import com.example.uikit.ui.captionRegular
import com.example.uikit.ui.cornerRadius
import com.example.uikit.ui.description
import com.example.uikit.ui.inputBackground
import com.example.uikit.ui.spacing12
import com.example.uikit.ui.spacing16
import com.example.uikit.ui.spacing20
import com.example.uikit.ui.spacing4
import com.example.uikit.ui.textMedium

/**
 * Экран «Проект»: фото и данные проекта.
 *
 * @param viewModel ViewModel экрана.
 * @param onBack вызывается при нажатии на «назад».
 * @param modifier модификатор для внешних настроек.
 */
@Composable
fun ProjectDetailsScreen(
    viewModel: ProjectDetailsViewModel,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val state by viewModel.state.collectAsState()
    var notice by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            when (event) {
                is ProjectDetailsEvent.ShowError -> notice = event.error.toUserMessage()
            }
        }
    }

    ProjectDetailsContent(
        state = state,
        notice = notice,
        onBack = onBack,
        onRetry = viewModel::load,
        onUserActivity = viewModel::onUserActivity,
        onNoticeDismiss = { notice = null },
        modifier = modifier
    )
}

/**
 * Внешний вид экрана «Проект».
 *
 * @param state состояние экрана.
 * @param notice текст уведомления; null, если уведомления нет.
 * @param onBack вызывается при нажатии на «назад».
 * @param onRetry вызывается при нажатии на «Повторить».
 * @param onUserActivity вызывается при любом касании экрана (учёт активности пользователя).
 * @param onNoticeDismiss вызывается, когда уведомление нужно убрать.
 * @param modifier модификатор для внешних настроек.
 */
@Composable
private fun ProjectDetailsContent(
    state: ProjectDetailsUiState,
    notice: String?,
    onBack: () -> Unit,
    onRetry: () -> Unit,
    onUserActivity: () -> Unit,
    onNoticeDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val project = state.project

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.White)
            // Следит за касаниями, не перехватывая их у вложенных элементов.
            .pointerInput(Unit) {
                awaitEachGesture {
                    awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
                    onUserActivity()
                }
            }
    ) {
        Column(modifier = Modifier.fillMaxSize().statusBarsPadding()) {
            AppHeader(
                title = project?.title ?: "Проект",
                onBack = onBack,
                modifier = Modifier.padding(
                    start = spacing20,
                    end = spacing20,
                    top = spacing16,
                    bottom = spacing20
                )
            )

            Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                when {
                    project != null -> ProjectInfo(project)
                    state.isLoading -> CircularProgressIndicator(
                        color = accent,
                        modifier = Modifier.align(Alignment.Center)
                    )
                    else -> AppButton(
                        text = "Повторить",
                        onClick = onRetry,
                        size = AppButtonSize.Small,
                        style = AppButtonStyle.Outlined,
                        modifier = Modifier.align(Alignment.Center)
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

/**
 * Фото и список данных проекта.
 *
 * @param project проект для показа.
 */
@Composable
private fun ProjectInfo(project: Project) {
    val uriHandler = LocalUriHandler.current
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = spacing20),
        verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(spacing16)
    ) {
        val shape = RoundedCornerShape(cornerRadius)
        AsyncImage(
            model = project.imageUrl,
            contentDescription = "Фото проекта",
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(4f / 3f)
                .clip(shape)
                .background(inputBackground)
        )
        InfoRow("Тип", project.type)
        InfoRow("Дата начала", project.startDate.toDisplayText())
        InfoRow("Дата окончания", project.endDate.toDisplayText())
        InfoRow("Кому", project.audience)
        InfoRow("Категория", project.category)
        InfoRow(
            label = "Источник описания",
            value = project.source,
            valueColor = accent,
            onClick = { runCatching { uriHandler.openUri(project.source) } }
        )
        Spacer(modifier = Modifier.height(spacing12))
    }
}

/**
 * Строка данных: серая подпись и значение под ней.
 *
 * @param label подпись.
 * @param value значение.
 * @param valueColor цвет значения.
 * @param onClick вызывается при нажатии на строку; null, если строка не нажимается.
 */
@Composable
private fun InfoRow(
    label: String,
    value: String,
    valueColor: Color = Color.Black,
    onClick: (() -> Unit)? = null
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
    ) {
        Text(text = label, style = captionRegular, color = description)
        Spacer(modifier = Modifier.height(spacing4))
        Text(text = value, style = textMedium, color = valueColor)
    }
}