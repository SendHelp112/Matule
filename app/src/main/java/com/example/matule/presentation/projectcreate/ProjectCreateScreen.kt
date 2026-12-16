package com.example.matule.presentation.projectcreate

import android.content.ActivityNotFoundException
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.matule.domain.model.ProjectAudience
import com.example.matule.domain.model.ProjectCategory
import com.example.matule.domain.model.ProjectPhoto
import com.example.matule.domain.model.ProjectType
import com.example.matule.presentation.common.CameraFiles
import com.example.matule.presentation.common.DateMaskTransformation
import com.example.matule.presentation.common.ErrorSnackBar
import com.example.matule.presentation.common.PhotoReader
import com.example.matule.presentation.common.PhotoSourceSheet
import com.example.matule.presentation.common.toUserMessage
import com.example.uikit.components.AppButton
import com.example.uikit.components.AppHeader
import com.example.uikit.components.AppSelect
import com.example.uikit.components.AppTextField
import com.example.uikit.components.SelectOption
import com.example.uikit.components.addAll
import com.example.uikit.ui.captionRegular
import com.example.uikit.ui.cornerRadius
import com.example.uikit.ui.description
import com.example.uikit.ui.error
import com.example.uikit.ui.inputBackground
import com.example.uikit.ui.inputIcon
import com.example.uikit.ui.spacing16
import com.example.uikit.ui.spacing20
import com.example.uikit.ui.spacing4
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** Подсказка в пустых полях дат. */
private const val DATE_PLACEHOLDER = "--.--.----"

/**
 * Экран «Создание проекта».
 *
 * @param viewModel ViewModel экрана.
 * @param onCreated вызывается, когда проект создан (нужно вернуться к списку).
 * @param modifier модификатор для внешних настроек.
 */
@Composable
fun ProjectCreateScreen(
    viewModel: ProjectCreateViewModel,
    onCreated: () -> Unit,
    modifier: Modifier = Modifier
) {
    val state by viewModel.state.collectAsState()
    var notice by remember { mutableStateOf<String?>(null) }
    var showSourceSheet by rememberSaveable { mutableStateOf(false) }
    // Адрес, куда камера пишет снимок; сохраняется, если Activity пересоздадут, пока открыта камера.
    var cameraUri by rememberSaveable { mutableStateOf<Uri?>(null) }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    // Общая обработка выбранного фото (из галереи или с камеры).
    val onPhotoPicked: (Uri, Boolean) -> Unit = { uri, isTemporary ->
        scope.launch {
            val photo = withContext(Dispatchers.IO) {
                PhotoReader.read(context, uri).also {
                    if (isTemporary) CameraFiles.clear(context)
                }
            }
            if (photo != null) viewModel.onPhotoSelected(photo)
            else notice = "Не удалось прочитать фото"
        }
    }

    val galleryLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) onPhotoPicked(uri, false)
    }

    val cameraLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.TakePicture()
    ) { success ->
        val uri = cameraUri
        cameraUri = null
        if (success && uri != null) onPhotoPicked(uri, true)
    }

    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            when (event) {
                ProjectCreateEvent.Created -> onCreated()
                is ProjectCreateEvent.ShowError -> notice = event.error.toUserMessage()
            }
        }
    }

    ProjectCreateContent(
        state = state,
        notice = notice,
        onTypeChange = viewModel::onTypeChange,
        onTitleChange = viewModel::onTitleChange,
        onStartDateChange = viewModel::onStartDateChange,
        onEndDateChange = viewModel::onEndDateChange,
        onAudienceChange = viewModel::onAudienceChange,
        onSourceChange = viewModel::onSourceChange,
        onCategoryChange = viewModel::onCategoryChange,
        onPhotoClick = { showSourceSheet = true },
        onSubmit = viewModel::onSubmit,
        onNoticeDismiss = { notice = null },
        modifier = modifier
    )

    if (showSourceSheet) {
        PhotoSourceSheet(
            onGalleryClick = {
                showSourceSheet = false
                galleryLauncher.launch(
                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                )
            },
            onCameraClick = {
                showSourceSheet = false
                val uri = CameraFiles.newPhotoUri(context)
                cameraUri = uri
                try {
                    cameraLauncher.launch(uri)
                } catch (e: ActivityNotFoundException) {
                    cameraUri = null
                    notice = "На устройстве нет приложения камеры"
                }
            },
            onDismiss = { showSourceSheet = false }
        )
    }
}

/**
 * Внешний вид экрана «Создание проекта».
 *
 * @param state состояние формы.
 * @param notice текст уведомления; null, если уведомления нет.
 * @param onTypeChange вызывается при выборе типа.
 * @param onTitleChange вызывается при изменении названия.
 * @param onStartDateChange вызывается при изменении даты начала.
 * @param onEndDateChange вызывается при изменении даты окончания.
 * @param onAudienceChange вызывается при выборе «Кому».
 * @param onSourceChange вызывается при изменении источника описания.
 * @param onCategoryChange вызывается при выборе категории.
 * @param onPhotoClick вызывается при нажатии на плитку фото.
 * @param onSubmit вызывается при нажатии на «Подтвердить».
 * @param onNoticeDismiss вызывается, когда уведомление нужно убрать.
 * @param modifier модификатор для внешних настроек.
 */
@Composable
private fun ProjectCreateContent(
    state: ProjectCreateUiState,
    notice: String?,
    onTypeChange: (ProjectType) -> Unit,
    onTitleChange: (String) -> Unit,
    onStartDateChange: (String) -> Unit,
    onEndDateChange: (String) -> Unit,
    onAudienceChange: (ProjectAudience) -> Unit,
    onSourceChange: (String) -> Unit,
    onCategoryChange: (ProjectCategory) -> Unit,
    onPhotoClick: () -> Unit,
    onSubmit: () -> Unit,
    onNoticeDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier.fillMaxSize().background(Color.White)) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = spacing20, vertical = spacing16),
            verticalArrangement = Arrangement.spacedBy(spacing16)
        ) {
            AppHeader(title = "Создать проект", centered = true)

            EnumSelect(
                label = "Тип",
                placeholder = "Выберите тип",
                entries = ProjectType.entries,
                titleOf = { it.title },
                selected = state.type,
                onSelect = onTypeChange,
                showError = state.showErrors
            )
            AppTextField(
                value = state.title,
                onValueChange = onTitleChange,
                label = "Название проекта",
                placeholderText = "Введите имя",
                errorText = state.titleError.takeIf { state.showErrors }
            )
            AppTextField(
                value = state.startDate,
                onValueChange = onStartDateChange,
                label = "Дата начала",
                placeholderText = DATE_PLACEHOLDER,
                errorText = state.startDateError.takeIf { state.showErrors },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                visualTransformation = DateMaskTransformation
            )
            AppTextField(
                value = state.endDate,
                onValueChange = onEndDateChange,
                label = "Дата окончания",
                placeholderText = DATE_PLACEHOLDER,
                errorText = state.endDateError.takeIf { state.showErrors },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                visualTransformation = DateMaskTransformation
            )
            EnumSelect(
                label = "Кому",
                placeholder = "Выберите кому",
                entries = ProjectAudience.entries,
                titleOf = { it.title },
                selected = state.audience,
                onSelect = onAudienceChange,
                showError = state.showErrors
            )
            AppTextField(
                value = state.source,
                onValueChange = onSourceChange,
                label = "Источник описания",
                placeholderText = "example.com",
                errorText = state.sourceError.takeIf { state.showErrors },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri)
            )
            EnumSelect(
                label = "Категория",
                placeholder = "Выберите категорию",
                entries = ProjectCategory.entries,
                titleOf = { it.title },
                selected = state.category,
                onSelect = onCategoryChange,
                showError = state.showErrors
            )

            PhotoTile(
                photo = state.photo,
                showError = state.showErrors && state.photo == null,
                onClick = onPhotoClick,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )

            AppButton(
                text = "Подтвердить",
                onClick = onSubmit,
                modifier = Modifier.fillMaxWidth(),
                enabled = !state.isSubmitting
            )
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
 * Селект с подписью сверху и сообщением об ошибке снизу для значений перечисления.
 * Один компонент для всех трёх списков формы (тип, «Кому», категория).
 *
 * @param T тип значения (перечисление из DOMAIN).
 * @param label подпись над селектом.
 * @param placeholder подсказка, пока ничего не выбрано.
 * @param entries все варианты выбора.
 * @param titleOf возвращает текст варианта для показа.
 * @param selected выбранное значение; null, если не выбрано.
 * @param onSelect вызывается при выборе, получает выбранное значение.
 * @param showError true: показать «Выберите значение», если ничего не выбрано.
 */
@Composable
private fun <T> EnumSelect(
    label: String,
    placeholder: String,
    entries: List<T>,
    titleOf: (T) -> String,
    selected: T?,
    onSelect: (T) -> Unit,
    showError: Boolean
) {
    Column {
        Text(text = label, style = captionRegular, color = description)
        Spacer(modifier = Modifier.height(spacing4))
        AppSelect(
            options = entries.map { SelectOption(titleOf(it)) },
            selected = selected?.let { SelectOption(titleOf(it)) },
            onSelect = { option ->
                entries.firstOrNull { titleOf(it) == option.text }?.let(onSelect)
            },
            placeholderText = placeholder,
            sheetTitle = label
        )
        if (showError && selected == null) {
            Spacer(modifier = Modifier.height(spacing4))
            Text(text = "Выберите значение", style = captionRegular, color = error)
        }
    }
}

/**
 * Квадратная плитка фото: с плюсом, пока фото нет, и с выбранным снимком после выбора.
 *
 * @param photo выбранное фото; null, если не выбрано.
 * @param showError true: обвести плитку цветом ошибки.
 * @param onClick вызывается при нажатии на плитку.
 * @param modifier модификатор для внешних настроек (положение).
 */
@Composable
private fun PhotoTile(
    photo: ProjectPhoto?,
    showError: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(cornerRadius)
    val bitmap = remember(photo) {
        photo?.let { BitmapFactory.decodeByteArray(it.bytes, 0, it.bytes.size)?.asImageBitmap() }
    }
    Box(
        modifier = modifier
            .fillMaxWidth(0.55f)
            .aspectRatio(1f)
            .clip(shape)
            .background(inputBackground)
            .then(if (showError) Modifier.border(1.dp, error, shape) else Modifier)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        if (bitmap != null) {
            Image(
                bitmap = bitmap,
                contentDescription = "Фото проекта",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Icon(
                painter = painterResource(addAll),
                contentDescription = "Добавить фото",
                tint = inputIcon,
                modifier = Modifier.size(40.dp)
            )
        }
    }
}