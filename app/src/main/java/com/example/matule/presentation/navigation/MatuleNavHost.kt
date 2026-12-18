package com.example.matule.presentation.navigation

import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.matule.di.AppContainer
import com.example.matule.domain.model.StartDestination
import com.example.matule.presentation.common.BiometricHelper
import com.example.matule.presentation.common.viewModelFactoryOf
import com.example.matule.presentation.document.PdfViewerScreen
import com.example.matule.presentation.home.HomeScreen
import com.example.matule.presentation.home.HomeViewModel
import com.example.matule.presentation.login.LoginScreen
import com.example.matule.presentation.login.LoginViewModel
import com.example.matule.presentation.pin.PinCreateScreen
import com.example.matule.presentation.pin.PinCreateViewModel
import com.example.matule.presentation.pin.PinEnterScreen
import com.example.matule.presentation.pin.PinEnterViewModel
import com.example.matule.presentation.profile.ProfileScreen
import com.example.matule.presentation.profile.ProfileViewModel
import com.example.matule.presentation.profilecreate.ProfileCreateScreen
import com.example.matule.presentation.profilecreate.ProfileCreateViewModel
import com.example.matule.presentation.profilepassword.ProfilePasswordScreen
import com.example.matule.presentation.profilepassword.ProfilePasswordViewModel
import com.example.matule.presentation.splash.SplashScreen
import com.example.uikit.ui.description
import com.example.uikit.ui.title3Semibold
import com.example.matule.presentation.catalog.CatalogScreen
import com.example.matule.presentation.catalog.CatalogViewModel
import com.example.matule.presentation.cart.CartScreen
import com.example.matule.presentation.cart.CartViewModel
import com.example.matule.presentation.projectcreate.ProjectCreateScreen
import com.example.matule.presentation.projectcreate.ProjectCreateViewModel
import com.example.matule.presentation.projects.ProjectsScreen
import com.example.matule.presentation.projects.ProjectsViewModel
import androidx.navigation.NavType
import androidx.navigation.navArgument
import com.example.matule.presentation.common.NotificationPermissionEffect
import com.example.matule.presentation.projectdetails.ProjectDetailsScreen
import com.example.matule.presentation.projectdetails.ProjectDetailsViewModel

/**
 * Граф навигации приложения. Запоминает последний открытый экран (из [Routes.restorable]),
 * чтобы вернуть его после перезапуска. Нижняя панель общая для всех экранов с вкладками.
 *
 * @param container контейнер зависимостей.
 * @param modifier модификатор для внешних настроек.
 */
@Composable
fun MatuleNavHost(container: AppContainer, modifier: Modifier = Modifier) {
    val navController = rememberNavController()
    val activity = LocalActivity.current as FragmentActivity
    val biometric = remember { BiometricHelper(activity) }
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    // После входа один раз просим разрешение на уведомления.
    NotificationPermissionEffect(enabled = currentRoute in Routes.authorized)

    DisposableEffect(navController) {
        val listener = NavController.OnDestinationChangedListener { _, destination, arguments ->
            val route = destination.route ?: return@OnDestinationChangedListener
            // Для просмотра проекта запоминаем конкретный адрес вместе с идентификатором.
            val screen = if (route == Routes.PROJECT_DETAILS) {
                arguments?.getString("projectId")?.let { Routes.projectDetails(it) }
            } else {
                route
            }
            if (screen != null && Routes.isRestorable(screen)) {
                container.screenStateRepository.saveLastScreen(screen)
            }
        }
        navController.addOnDestinationChangedListener(listener)
        onDispose { navController.removeOnDestinationChangedListener(listener) }
    }

    /** Открывает вкладку «с чистого листа»: стек очищается, повторное нажатие ничего не дублирует. */
    val navigateToTab: (String) -> Unit = { route ->
        navController.navigate(route) {
            popUpTo(navController.graph.id)
            launchSingleTop = true
        }
    }

    Column(modifier = modifier) {
        NavHost(
            navController = navController,
            startDestination = Routes.SPLASH,
            modifier = Modifier.weight(1f)
        ) {
            composable(Routes.SPLASH) {
                SplashScreen(
                    onFinished = {
                        val lastScreen = container.screenStateRepository.getLastScreen()
                        val route = when (container.getStartDestinationUseCase()) {
                            StartDestination.LOGIN ->
                                lastScreen?.takeIf { it in Routes.guest } ?: Routes.LOGIN
                            StartDestination.PIN_ENTER -> Routes.PIN_ENTER
                            StartDestination.PIN_CREATE -> Routes.PIN_CREATE
                        }
                        navController.navigate(route) {
                            popUpTo(Routes.SPLASH) { inclusive = true }
                        }
                    }
                )
            }

            composable(Routes.LOGIN) {
                val viewModel: LoginViewModel = viewModel(
                    factory = viewModelFactoryOf { LoginViewModel(container.loginUseCase) }
                )
                LoginScreen(
                    viewModel = viewModel,
                    onLoggedIn = {
                        navController.navigate(Routes.PIN_CREATE) {
                            popUpTo(Routes.LOGIN) { inclusive = true }
                        }
                    },
                    onRegister = { navController.navigate(Routes.PROFILE_CREATE) }
                )
            }

            composable(Routes.PROFILE_CREATE) {
                val viewModel: ProfileCreateViewModel = viewModel(
                    factory = viewModelFactoryOf {
                        ProfileCreateViewModel(container.registrationDraftRepository)
                    }
                )
                ProfileCreateScreen(
                    viewModel = viewModel,
                    onNext = { navController.navigate(Routes.PROFILE_PASSWORD) }
                )
            }

            composable(Routes.PROFILE_PASSWORD) {
                val viewModel: ProfilePasswordViewModel = viewModel(
                    factory = viewModelFactoryOf {
                        ProfilePasswordViewModel(
                            container.registrationDraftRepository,
                            container.registerUseCase
                        )
                    }
                )
                ProfilePasswordScreen(
                    viewModel = viewModel,
                    onRegistered = {
                        navController.navigate(Routes.PIN_CREATE) {
                            popUpTo(Routes.LOGIN) { inclusive = true }
                        }
                    }
                )
            }

            composable(Routes.PIN_CREATE) {
                val viewModel: PinCreateViewModel = viewModel(
                    factory = viewModelFactoryOf { PinCreateViewModel(container.createPinUseCase) }
                )
                PinCreateScreen(
                    viewModel = viewModel,
                    onCreated = {
                        navController.navigate(Routes.HOME) {
                            popUpTo(Routes.PIN_CREATE) { inclusive = true }
                        }
                    }
                )
            }

            composable(Routes.PIN_ENTER) {
                val viewModel: PinEnterViewModel = viewModel(
                    factory = viewModelFactoryOf { PinEnterViewModel(container.verifyPinUseCase) }
                )
                PinEnterScreen(
                    viewModel = viewModel,
                    biometric = biometric,
                    onSuccess = {
                        // После входа возвращаем пользователя на экран, где он был до закрытия приложения.
                        val target = container.screenStateRepository.getLastScreen()
                            ?.takeIf { Routes.isAuthorized(it) }
                            ?: Routes.HOME
                        navController.navigate(target) {
                            popUpTo(Routes.PIN_ENTER) { inclusive = true }
                        }
                    }
                )
            }

            composable(Routes.HOME) {
                val viewModel: HomeViewModel = viewModel(
                    factory = viewModelFactoryOf {
                        HomeViewModel(
                            container.getPromotionsUseCase,
                            container.getProductsUseCase,
                            container.getCartUseCase,
                            container.toggleCartItemUseCase,
                            container.getHomeCacheUseCase
                        )
                    }
                )
                HomeScreen(
                    viewModel = viewModel,
                    onSearchClick = { navigateToTab(Routes.CATALOG) }
                )
            }

            composable(Routes.CATALOG) {
                val viewModel: CatalogViewModel = viewModel(
                    factory = viewModelFactoryOf {
                        CatalogViewModel(
                            container.getProductsUseCase,
                            container.getCartUseCase,
                            container.toggleCartItemUseCase
                        )
                    }
                )
                CatalogScreen(
                    viewModel = viewModel,
                    onOpenCart = { navController.navigate(Routes.CART) },
                    onOpenProfile = { navigateToTab(Routes.PROFILE) }
                )
            }

            composable(Routes.CART) {
                val viewModel: CartViewModel = viewModel(
                    factory = viewModelFactoryOf {
                        CartViewModel(
                            container.getCartUseCase,
                            container.changeCartCountUseCase,
                            container.removeFromCartUseCase,
                            container.clearCartUseCase,
                            container.placeOrderUseCase
                        )
                    }
                )
                CartScreen(
                    viewModel = viewModel,
                    onBack = { navController.popBackStack() },
                    onOrderCompleted = { navigateToTab(Routes.HOME) }
                )
            }
            composable(Routes.PROJECTS) {
                val viewModel: ProjectsViewModel = viewModel(
                    factory = viewModelFactoryOf { ProjectsViewModel(container.getProjectsUseCase) }
                )
                ProjectsScreen(
                    viewModel = viewModel,
                    onCreateClick = { navController.navigate(Routes.PROJECT_CREATE) },
                    onOpenProject = { id -> navController.navigate(Routes.projectDetails(id)) }
                )
            }

            composable(Routes.PROJECT_CREATE) {
                val viewModel: ProjectCreateViewModel = viewModel(
                    factory = viewModelFactoryOf {
                        ProjectCreateViewModel(container.createProjectUseCase, container.analyticsTracker)
                    }
                )
                ProjectCreateScreen(
                    viewModel = viewModel,
                    onCreated = { navController.popBackStack() }
                )
            }

            composable(
                route = Routes.PROJECT_DETAILS,
                arguments = listOf(navArgument("projectId") { type = NavType.StringType })
            ) { entry ->
                val projectId = entry.arguments?.getString("projectId").orEmpty()
                val viewModel: ProjectDetailsViewModel = viewModel(
                    factory = viewModelFactoryOf {
                        ProjectDetailsViewModel(
                            projectId,
                            container.getProjectUseCase,
                            container.trackProjectActivityUseCase
                        )
                    }
                )
                ProjectDetailsScreen(
                    viewModel = viewModel,
                    onBack = { navController.popBackStack() }
                )
            }

            composable(Routes.PROFILE) {
                val viewModel: ProfileViewModel = viewModel(
                    factory = viewModelFactoryOf {
                        ProfileViewModel(
                            container.getProfileUseCase,
                            container.logoutUseCase,
                            container.settingsRepository,
                            container.cancelRemindersUseCase
                        )
                    }
                )
                ProfileScreen(
                    viewModel = viewModel,
                    onOpenPolicy = { navController.navigate(Routes.POLICY) },
                    onOpenAgreement = { navController.navigate(Routes.AGREEMENT) },
                    onLoggedOut = {
                        navController.navigate(Routes.LOGIN) {
                            popUpTo(navController.graph.id) { inclusive = true }
                        }
                    }
                )
            }

            composable(Routes.POLICY) {
                PdfViewerScreen(
                    title = "Политика конфиденциальности",
                    assetName = "privacy_policy.pdf",
                    onBack = { navController.popBackStack() }
                )
            }

            composable(Routes.AGREEMENT) {
                PdfViewerScreen(
                    title = "Пользовательское соглашение",
                    assetName = "user_agreement.pdf",
                    onBack = { navController.popBackStack() }
                )
            }
        }

        if (shouldShowTabBar(currentRoute)) {
            MainTabBar(currentRoute = currentRoute, onNavigate = navigateToTab)
        }
    }
}