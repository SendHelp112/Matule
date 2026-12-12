package com.example.matule.presentation.profilecreate

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.matule.domain.model.Gender
import com.example.uikit.components.AppButton
import com.example.uikit.components.AppSelect
import com.example.uikit.components.AppTextField
import com.example.uikit.components.SelectOption
import com.example.uikit.ui.captionRegular
import com.example.uikit.ui.description
import com.example.uikit.ui.title1ExtraBold
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.util.Locale

/** Самый ранний год, доступный для выбора в календаре. */
private const val MIN_BIRTH_YEAR = 1920

/** Формат даты на экране: «28 февраля 1991». */
private val DATE_FORMAT: DateTimeFormatter =
    DateTimeFormatter.ofPattern("d MMMM yyyy", Locale.forLanguageTag("ru"))

/** Варианты выбора пола и их соответствие значениям [Gender]. */
private val genderOptions = mapOf(
    Gender.MALE to SelectOption("Мужской"),
    Gender.FEMALE to SelectOption("Женский")
)

/**
 * Экран «Создание профиля».
 *
 * @param viewModel ViewModel экрана.
 * @param onNext вызывается, когда данные проверены и можно переходить к созданию пароля.
 * @param modifier модификатор для внешних настроек.
 */
@Composable
fun ProfileCreateScreen(
    viewModel: ProfileCreateViewModel,
    onNext: () -> Unit,
    modifier: Modifier = Modifier
) {
    val state by viewModel.state.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            when (event) {
                ProfileCreateEvent.Next -> onNext()
            }
        }
    }

    ProfileCreateContent(
        state = state,
        onFirstNameChange = viewModel::onFirstNameChange,
        onMiddleNameChange = viewModel::onMiddleNameChange,
        onLastNameChange = viewModel::onLastNameChange,
        onBirthDateChange = viewModel::onBirthDateChange,
        onGenderChange = viewModel::onGenderChange,
        onEmailChange = viewModel::onEmailChange,
        onNextClick = viewModel::onNextClick,
        modifier = modifier
    )
}

/**
 * Внешний вид экрана «Создание профиля».
 *
 * @param state состояние экрана.
 * @param onFirstNameChange вызывается при изменении имени.
 * @param onMiddleNameChange вызывается при изменении отчества.
 * @param onLastNameChange вызывается при изменении фамилии.
 * @param onBirthDateChange вызывается при выборе даты рождения.
 * @param onGenderChange вызывается при выборе пола.
 * @param onEmailChange вызывается при изменении почты.
 * @param onNextClick вызывается при нажатии на «Далее».
 * @param modifier модификатор для внешних настроек.
 */
@Composable
private fun ProfileCreateContent(
    state: ProfileCreateUiState,
    onFirstNameChange: (String) -> Unit,
    onMiddleNameChange: (String) -> Unit,
    onLastNameChange: (String) -> Unit,
    onBirthDateChange: (java.time.LocalDate) -> Unit,
    onGenderChange: (Gender) -> Unit,
    onEmailChange: (String) -> Unit,
    onNextClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color.White)
            .systemBarsPadding()
            .imePadding()
            .padding(horizontal = 20.dp)
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
        ) {
            Spacer(modifier = Modifier.height(24.dp))
            Text(text = "Создание Профиля", style = title1ExtraBold, color = Color.Black)
            Spacer(modifier = Modifier.height(24.dp))
            Text(
                text = "Без профиля вы не сможете создавать проекты.",
                style = captionRegular,
                color = description
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "В профиле будут храниться результаты проектов и ваши описания.",
                style = captionRegular,
                color = description
            )
            Spacer(modifier = Modifier.height(32.dp))

            Column(verticalArrangement = Arrangement.spacedBy(24.dp)) {
                AppTextField(
                    value = state.firstName,
                    onValueChange = onFirstNameChange,
                    placeholderText = "Имя"
                )
                AppTextField(
                    value = state.middleName,
                    onValueChange = onMiddleNameChange,
                    placeholderText = "Отчество"
                )
                AppTextField(
                    value = state.lastName,
                    onValueChange = onLastNameChange,
                    placeholderText = "Фамилия"
                )
                BirthDateField(value = state.birthDate, onChange = onBirthDateChange)
                AppSelect(
                    options = genderOptions.values.toList(),
                    selected = state.gender?.let { genderOptions[it] },
                    onSelect = { option ->
                        genderOptions.entries.firstOrNull { it.value == option }
                            ?.let { onGenderChange(it.key) }
                    },
                    placeholderText = "Пол",
                    sheetTitle = "Пол"
                )
                AppTextField(
                    value = state.email,
                    onValueChange = onEmailChange,
                    placeholderText = "Почта",
                    errorText = state.emailError,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email)
                )
            }
            Spacer(modifier = Modifier.height(24.dp))
        }

        AppButton(text = "Далее", onClick = onNextClick, enabled = state.canSubmit)
        Spacer(modifier = Modifier.height(24.dp))
    }
}

/**
 * Поле даты рождения. Выглядит как поле ввода; по нажатию открывается календарь.
 *
 * @param value выбранная дата; `null`, если не выбрана.
 * @param onChange вызывается, когда пользователь выбрал дату.
 * @param modifier модификатор для внешних настроек.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun BirthDateField(
    value: LocalDate?,
    onChange: (LocalDate) -> Unit,
    modifier: Modifier = Modifier
) {
    var showPicker by remember { mutableStateOf(false) }

    Box(modifier = modifier) {
        AppTextField(
            value = value?.format(DATE_FORMAT).orEmpty(),
            onValueChange = {},
            placeholderText = "Дата рождения",
            enabled = false
        )
        // Прозрачный слой поверх поля: ловит нажатие и открывает календарь.
        Box(
            modifier = Modifier
                .matchParentSize()
                .clickable { showPicker = true }
        )
    }

    if (showPicker) {
        val pickerState = rememberDatePickerState(
            initialSelectedDateMillis = value?.toUtcMillis(),
            yearRange = MIN_BIRTH_YEAR..LocalDate.now().year,
            selectableDates = object : SelectableDates {
                // Нельзя выбрать дату из будущего.
                override fun isSelectableDate(utcTimeMillis: Long): Boolean =
                    utcTimeMillis <= LocalDate.now().toUtcMillis()
            }
        )
        DatePickerDialog(
            onDismissRequest = { showPicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        pickerState.selectedDateMillis?.let { onChange(it.toLocalDate()) }
                        showPicker = false
                    }
                ) { Text("Готово") }
            },
            dismissButton = {
                TextButton(onClick = { showPicker = false }) { Text("Отмена") }
            }
        ) {
            DatePicker(state = pickerState)
        }
    }
}

/** Календарь Material работает с датами как с миллисекундами в UTC: преобразуем туда. */
private fun LocalDate.toUtcMillis(): Long =
    atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()

/** Преобразует миллисекунды UTC из календаря обратно в дату. */
private fun Long.toLocalDate(): LocalDate =
    Instant.ofEpochMilli(this).atZone(ZoneOffset.UTC).toLocalDate()