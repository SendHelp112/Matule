package com.example.matule.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.activity.compose.LocalActivity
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
import com.example.matule.presentation.login.LoginScreen
import com.example.matule.presentation.login.LoginViewModel
import com.example.matule.presentation.pin.PinCreateScreen
import com.example.matule.presentation.pin.PinCreateViewModel
import com.example.matule.presentation.pin.PinEnterScreen
import com.example.matule.presentation.pin.PinEnterViewModel
import com.example.matule.presentation.profilecreate.ProfileCreateScreen
import com.example.matule.presentation.profilecreate.ProfileCreateViewModel
import com.example.matule.presentation.profilepassword.ProfilePasswordScreen
import com.example.matule.presentation.profilepassword.ProfilePasswordViewModel
import com.example.matule.presentation.splash.SplashScreen

/** Описание заглушки экрана: название и экраны, на которые с неё можно перейти. */
private class Stub(val title: String, val targets: List<String>)

/** Временные заглушки экранов, которые ещё не готовы. Заменяются настоящими экранами. */
private val stubs = mapOf(
    Routes.PROFILE to Stub("Профиль", listOf(Routes.LOGIN))
)

/**
 * Граф навигации приложения. Запоминает последний открытый экран (кроме заставки),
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
            if (route != null && route != Routes.SPLASH) {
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
                    val route = when (container.getStartDestinationUseCase()) {
                        StartDestination.LOGIN -> Routes.LOGIN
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
                    navController.navigate(Routes.PROFILE) {
                        popUpTo(Routes.PIN_ENTER) { inclusive = true }
                    }
                }
            )
        }

        stubs.forEach { (route, stub) ->
            composable(route) {
                PlaceholderScreen(
                    title = stub.title,
                    targets = stub.targets,
                    onNavigate = { navController.navigate(it) }
                )
            }
        }
    }
}