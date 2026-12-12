package com.example.matule.presentation.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.matule.presentation.common.ErrorSnackBar
import com.example.uikit.components.AppButton
import com.example.uikit.components.AppButtonSize
import com.example.uikit.components.AppButtonStyle
import com.example.uikit.components.AppTabBar
import com.example.uikit.components.AppToggle
import com.example.uikit.components.TabItem
import com.example.uikit.components.tabCatalog
import com.example.uikit.components.tabHome
import com.example.uikit.components.tabProfile
import com.example.uikit.components.tabProjects
import com.example.uikit.ui.description
import com.example.uikit.ui.error
import com.example.uikit.ui.textMedium
import com.example.uikit.ui.textRegular
import com.example.uikit.ui.title1ExtraBold
import com.example.uikit.ui.title3Semibold

/** Пункты нижней панели. В этом спринте готов только «Профиль». */
private val tabs = listOf(
    TabItem("Главная", tabHome),
    TabItem("Каталог", tabCatalog),
    TabItem("Проекты", tabProjects),
    TabItem("Профиль", tabProfile)
)

/** Номер пункта «Профиль» в [tabs]. */
private const val PROFILE_TAB_INDEX = 3

/**
 * Экран «Профиль».
 *
 * @param viewModel ViewModel экрана.
 * @param onOpenPolicy вызывается при нажатии на «Политика конфиденциальности».
 * @param onOpenAgreement вызывается при нажатии на «Пользовательское соглашение».
 * @param onLoggedOut вызывается, когда пользователь вышел из аккаунта.
 * @param modifier модификатор для внешних настроек.
 */
@Composable
fun ProfileScreen(
    viewModel: ProfileViewModel,
    onOpenPolicy: () -> Unit,
    onOpenAgreement: () -> Unit,
    onLoggedOut: () -> Unit,
    modifier: Modifier = Modifier
) {
    val state by viewModel.state.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            when (event) {
                ProfileEvent.LoggedOut -> onLoggedOut()
            }
        }
    }

    ProfileContent(
        state = state,
        onRetry = viewModel::loadProfile,
        onOrdersClick = { viewModel.onComingSoon("Раздел «Мои заказы» появится позже") },
        onNotificationsChange = viewModel::onNotificationsChange,
        onOpenPolicy = onOpenPolicy,
        onOpenAgreement = onOpenAgreement,
        onLogoutClick = viewModel::onLogoutClick,
        onTabSelect = { index ->
            if (index != PROFILE_TAB_INDEX) {
                viewModel.onComingSoon("Этот раздел появится в следующих спринтах")
            }
        },
        onErrorDismiss = viewModel::onErrorDismiss,
        modifier = modifier
    )
}

/**
 * Внешний вид экрана «Профиль».
 *
 * @param state состояние экрана.
 * @param onRetry вызывается при нажатии на «Повторить».
 * @param onOrdersClick вызывается при нажатии на «Мои заказы».
 * @param onNotificationsChange вызывается при переключении тумблера.
 * @param onOpenPolicy вызывается при нажатии на «Политика конфиденциальности».
 * @param onOpenAgreement вызывается при нажатии на «Пользовательское соглашение».
 * @param onLogoutClick вызывается при нажатии на «Выход».
 * @param onTabSelect вызывается при выборе пункта нижней панели, получает его номер.
 * @param onErrorDismiss вызывается, когда уведомление нужно убрать.
 * @param modifier модификатор для внешних настроек.
 */
@Composable
private fun ProfileContent(
    state: ProfileUiState,
    onRetry: () -> Unit,
    onOrdersClick: () -> Unit,
    onNotificationsChange: (Boolean) -> Unit,
    onOpenPolicy: () -> Unit,
    onOpenAgreement: () -> Unit,
    onLogoutClick: () -> Unit,
    onTabSelect: (Int) -> Unit,
    onErrorDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier.fillMaxSize().background(Color.White)) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Содержимое занимает всю высоту над панелью и прокручивается на низких экранах;
            // ссылки при этом прижаты к низу (Spacer с весом).
            BoxWithConstraints(modifier = Modifier.weight(1f).fillMaxWidth()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = maxHeight)
                        .verticalScroll(rememberScrollState())
                        .statusBarsPadding()
                        .padding(horizontal = 20.dp)
                ) {
                    Spacer(modifier = Modifier.height(24.dp))
                    Text(
                        text = if (state.isLoading) "Загрузка…" else state.firstName,
                        style = title1ExtraBold,
                        color = Color.Black
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(text = state.email, style = textRegular, color = description)
                    if (state.loadFailed) {
                        Spacer(modifier = Modifier.height(12.dp))
                        AppButton(
                            text = "Повторить",
                            onClick = onRetry,
                            size = AppButtonSize.Small,
                            style = AppButtonStyle.Outlined
                        )
                    }

                    Spacer(modifier = Modifier.height(32.dp))
                    ProfileRow(emoji = "📋", title = "Мои заказы", onClick = onOrdersClick)
                    Spacer(modifier = Modifier.height(8.dp))
                    ProfileRow(emoji = "⚙️", title = "Уведомления") {
                        AppToggle(
                            checked = state.notificationsEnabled,
                            onCheckedChange = onNotificationsChange
                        )
                    }

                    Spacer(modifier = Modifier.weight(1f))
                    ProfileLink("Политика конфиденциальности", description, onOpenPolicy)
                    ProfileLink("Пользовательское соглашение", description, onOpenAgreement)
                    ProfileLink("Выход", error, onLogoutClick)
                    Spacer(modifier = Modifier.height(16.dp))
                }
            }

            AppTabBar(
                items = tabs,
                selectedIndex = PROFILE_TAB_INDEX,
                onSelect = onTabSelect
            )
        }

        ErrorSnackBar(
            message = state.errorMessage,
            onDismiss = onErrorDismiss,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .systemBarsPadding()
        )
    }
}

/**
 * Строка списка профиля: смайлик, название и необязательный элемент справа.
 *
 * @param emoji смайлик слева.
 * @param title название пункта.
 * @param modifier модификатор для внешних настроек.
 * @param onClick вызывается при нажатии на строку; `null`, если строка не нажимается.
 * @param trailing содержимое справа (например, тумблер); `null`, если справа ничего нет.
 */
@Composable
private fun ProfileRow(
    emoji: String,
    title: String,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(56.dp)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = emoji, fontSize = 28.sp, modifier = Modifier.width(52.dp))
        Text(
            text = title,
            style = title3Semibold,
            color = Color.Black,
            modifier = Modifier.weight(1f)
        )
        trailing?.invoke()
    }
}
/**
 * Текстовая ссылка по центру экрана («Политика конфиденциальности», «Выход»).
 *
 * @param text текст ссылки.
 * @param color цвет текста.
 * @param onClick вызывается при нажатии.
 */
@Composable
private fun androidx.compose.foundation.layout.ColumnScope.ProfileLink(
    text: String,
    color: Color,
    onClick: () -> Unit
) {
    Text(
        text = text,
        style = textMedium,
        color = color,
        modifier = Modifier
            .align(Alignment.CenterHorizontally)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 12.dp)
    )
}