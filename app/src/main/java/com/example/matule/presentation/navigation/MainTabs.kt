package com.example.matule.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.example.uikit.components.AppTabBar
import com.example.uikit.components.TabItem
import com.example.uikit.components.tabCatalog
import com.example.uikit.components.tabHome
import com.example.uikit.components.tabProfile
import com.example.uikit.components.tabProjects

/**
 * Вкладка нижней панели.
 *
 * @param route экран, который открывается по нажатию на вкладку.
 * @param item подпись и иконка вкладки.
 * @param screens все экраны, на которых эта вкладка выглядит выбранной.
 */
private class MainTab(
    val route: String,
    val item: TabItem,
    val screens: Set<String> = setOf(route)
)

/** Вкладки в порядке показа. Создание проекта подсвечивает вкладку «Проекты». */
private val mainTabs = listOf(
    MainTab(Routes.HOME, TabItem("Главная", tabHome)),
    MainTab(Routes.CATALOG, TabItem("Каталог", tabCatalog)),
    MainTab(
        Routes.PROJECTS,
        TabItem("Проекты", tabProjects),
        setOf(Routes.PROJECTS, Routes.PROJECT_CREATE, Routes.PROJECT_DETAILS)
    ),
    MainTab(Routes.PROFILE, TabItem("Профиль", tabProfile))
)

/**
 * Нужно ли показывать нижнюю панель на экране [route].
 * Не показывается на входе, в корзине и на экранах документов.
 *
 * @param route идентификатор текущего экрана; null, если он ещё не определён.
 */
fun shouldShowTabBar(route: String?): Boolean = mainTabs.any { route in it.screens }

/**
 * Нижняя панель навигации приложения. Выбранная вкладка определяется по текущему экрану.
 *
 * @param currentRoute идентификатор текущего экрана.
 * @param onNavigate вызывается при нажатии на вкладку, получает экран, который нужно открыть.
 * @param modifier модификатор для внешних настроек.
 */
@Composable
fun MainTabBar(
    currentRoute: String?,
    onNavigate: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    AppTabBar(
        items = mainTabs.map { it.item },
        selectedIndex = mainTabs.indexOfFirst { currentRoute in it.screens },
        onSelect = { index -> onNavigate(mainTabs[index].route) },
        modifier = modifier
    )
}