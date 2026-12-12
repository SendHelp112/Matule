package com.example.matule.presentation.navigation

import androidx.activity.compose.LocalActivity
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.matule.di.AppContainer
import com.example.matule.domain.model.StartDestination
import com.example.matule.presentation.common.BiometricHelper
import com.example.matule.presentation.common.viewModelFactoryOf
import com.example.matule.presentation.document.PdfViewerScreen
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

/**
 * Граф навигации приложения. Запоминает последний открытый экран (из [Routes.restorable]),
 * чтобы вернуть его после перезапуска.
 *
 * @param container контейнер зависимостей.
 * @param modifier модификатор для внешних настроек.
 */
@Composable
fun MatuleNavHost(container: AppContainer, modifier: Modifier = Modifier) {
    val navController = rememberNavController()
    val activity = LocalActivity.current as FragmentActivity
    val biometric = remember { BiometricHelper(activity) }

    DisposableEffect(navController) {
        val listener = NavController.OnDestinationChangedListener { _, destination, _ ->
            val route = destination.route
            if (route != null && route in Routes.restorable) {
                container.screenStateRepository.saveLastScreen(route)
            }
        }
        navController.addOnDestinationChangedListener(listener)
        onDispose { navController.removeOnDestinationChangedListener(listener) }
    }

    NavHost(
        navController = navController,
        startDestination = Routes.SPLASH,
        modifier = modifier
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
                    navController.navigate(Routes.PROFILE) {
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
                        ?.takeIf { it in Routes.authorized }
                        ?: Routes.PROFILE
                    navController.navigate(target) {
                        popUpTo(Routes.PIN_ENTER) { inclusive = true }
                    }
                }
            )
        }

        composable(Routes.PROFILE) {
            val viewModel: ProfileViewModel = viewModel(
                factory = viewModelFactoryOf {
                    ProfileViewModel(
                        container.getProfileUseCase,
                        container.logoutUseCase,
                        container.settingsRepository
                    )
                }
            )
            ProfileScreen(
                viewModel = viewModel,
                onOpenPolicy = { navController.navigate(Routes.POLICY) },
                onOpenAgreement = { navController.navigate(Routes.AGREEMENT) },
                onLoggedOut = {
                    navController.navigate(Routes.LOGIN) {
                        popUpTo(Routes.PROFILE) { inclusive = true }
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
}