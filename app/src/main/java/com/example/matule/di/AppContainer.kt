package com.example.matule.di

import android.content.Context
import android.content.pm.ApplicationInfo
import com.example.matule.data.local.AppPreferences
import com.example.matule.data.local.PreferencesTokenProvider
import com.example.matule.data.repository.AuthRepositoryImpl
import com.example.matule.data.repository.CartRepositoryImpl
import com.example.matule.data.repository.CatalogRepositoryImpl
import com.example.matule.data.repository.OrderRepositoryImpl
import com.example.matule.data.repository.PinRepositoryImpl
import com.example.matule.data.repository.ProfileRepositoryImpl
import com.example.matule.data.repository.ProjectRepositoryImpl
import com.example.matule.data.repository.RegistrationDraftRepositoryImpl
import com.example.matule.data.repository.ScreenStateRepositoryImpl
import com.example.matule.data.repository.SessionRepositoryImpl
import com.example.matule.data.repository.SettingsRepositoryImpl
import com.example.matule.domain.repository.AuthRepository
import com.example.matule.domain.repository.CartRepository
import com.example.matule.domain.repository.CatalogRepository
import com.example.matule.domain.repository.OrderRepository
import com.example.matule.domain.repository.PinRepository
import com.example.matule.domain.repository.ProfileRepository
import com.example.matule.domain.repository.ProjectRepository
import com.example.matule.domain.repository.RegistrationDraftRepository
import com.example.matule.domain.repository.ScreenStateRepository
import com.example.matule.domain.repository.SessionRepository
import com.example.matule.domain.repository.SettingsRepository
import com.example.matule.domain.usecase.AddToCartUseCase
import com.example.matule.domain.usecase.ChangeCartCountUseCase
import com.example.matule.domain.usecase.CreatePinUseCase
import com.example.matule.domain.usecase.CreateProjectUseCase
import com.example.matule.domain.usecase.GetCartUseCase
import com.example.matule.domain.usecase.GetProductsUseCase
import com.example.matule.domain.usecase.GetProfileUseCase
import com.example.matule.domain.usecase.GetProjectsUseCase
import com.example.matule.domain.usecase.GetPromotionsUseCase
import com.example.matule.domain.usecase.GetStartDestinationUseCase
import com.example.matule.domain.usecase.LoginUseCase
import com.example.matule.domain.usecase.LogoutUseCase
import com.example.matule.domain.usecase.RegisterUseCase
import com.example.matule.domain.usecase.RemoveFromCartUseCase
import com.example.matule.domain.usecase.VerifyPinUseCase
import com.example.network.MatuleNetwork
import com.example.matule.domain.usecase.ToggleCartItemUseCase
import com.example.matule.domain.usecase.ClearCartUseCase
import com.example.matule.domain.usecase.PlaceOrderUseCase
import com.example.matule.data.notification.AlarmReminderScheduler
import com.example.matule.domain.service.ReminderScheduler
import com.example.matule.domain.usecase.AppBackgroundUseCase
import com.example.matule.domain.usecase.AppForegroundUseCase
import com.example.matule.domain.usecase.CancelRemindersUseCase
import com.example.matule.domain.usecase.GetProjectUseCase
import com.example.matule.domain.usecase.TrackProjectActivityUseCase
import com.example.matule.data.local.HomeCacheImpl
import com.example.matule.data.repository.CachingCatalogRepository
import com.example.matule.domain.repository.HomeCache
import com.example.matule.domain.usecase.GetHomeCacheUseCase
import com.example.matule.BuildConfig
import com.example.matule.data.analytics.AppMetricaTracker
import com.example.matule.data.analytics.LogcatAnalyticsTracker
import com.example.matule.domain.service.AnalyticsTracker

/**
 * Адрес сервера. `127.0.0.1` работает в эмуляторе при включённом пробросе порта
 * (`adb reverse tcp:8090 tcp:8090`).
 */
private const val BASE_URL = "http://127.0.0.1:8090"

/**
 * Контейнер зависимостей: создаёт все объекты приложения и хранит их в одном экземпляре.
 *
 * @param context Контекст приложения.
 */
class AppContainer(context: Context) {

    private val appContext = context.applicationContext
    private val preferences = AppPreferences(appContext)
    private val tokenProvider = PreferencesTokenProvider(preferences)

    private val network = MatuleNetwork(
        baseUrl = BASE_URL,
        tokenProvider = tokenProvider,
        isDebug = (appContext.applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE) != 0
    )

    /** Данные сессии. */
    val sessionRepository: SessionRepository = SessionRepositoryImpl(preferences, tokenProvider)

    /** PIN-код. */
    val pinRepository: PinRepository = PinRepositoryImpl(preferences)

    /** Последний открытый экран. */
    val screenStateRepository: ScreenStateRepository = ScreenStateRepositoryImpl(preferences)

    private val authRepository: AuthRepository = AuthRepositoryImpl(network.auth)
    private val profileRepository: ProfileRepository = ProfileRepositoryImpl(network.users)

    /** Сценарий входа. */
    val loginUseCase = LoginUseCase(authRepository, sessionRepository)

    /** Сценарий регистрации. */
    val registerUseCase = RegisterUseCase(authRepository, sessionRepository)

    /** Сценарий выхода. */
    val logoutUseCase = LogoutUseCase(
        authRepository, sessionRepository, pinRepository, screenStateRepository
    )

    /** Сценарий загрузки профиля. */
    val getProfileUseCase = GetProfileUseCase(profileRepository, sessionRepository)

    /** Сценарий выбора стартового экрана. */
    val getStartDestinationUseCase = GetStartDestinationUseCase(sessionRepository, pinRepository)

    /** Черновик регистрации (данные экрана «Создание профиля»). */
    val registrationDraftRepository: RegistrationDraftRepository =
        RegistrationDraftRepositoryImpl(preferences)

    /** Сценарий создания PIN-кода. */
    val createPinUseCase = CreatePinUseCase(pinRepository)

    /** Сценарий проверки PIN-кода. */
    val verifyPinUseCase = VerifyPinUseCase(pinRepository)

    /** Настройки приложения (например, уведомления). */
    val settingsRepository: SettingsRepository = SettingsRepositoryImpl(preferences)

    // ---------------------------- Спринт 4 ----------------------------

    /** Идентификатор текущего пользователя для корзины, заказов и проектов. */
    private val currentUserId: () -> String? = { sessionRepository.getUserId() } // ПРОВЕРЬ имя метода

    private val homeCache: HomeCache = HomeCacheImpl(appContext)
    private val catalogRepository: CatalogRepository = CachingCatalogRepository(
        delegate = CatalogRepositoryImpl(network.products, network.promotions, network.files),
        cache = homeCache
    )

    /** Сценарий получения сохранённого содержимого Главной. */
    val getHomeCacheUseCase = GetHomeCacheUseCase(homeCache)
    private val cartRepository: CartRepository =
        CartRepositoryImpl(network.cart, currentUserId)
    private val orderRepository: OrderRepository =
        OrderRepositoryImpl(network.orders, currentUserId)
    private val projectRepository: ProjectRepository =
        ProjectRepositoryImpl(network.projects, network.files, currentUserId)

    /** Сценарий получения акций. */
    val getPromotionsUseCase = GetPromotionsUseCase(catalogRepository)

    /** Сценарий получения товаров (фильтр и поиск). */
    val getProductsUseCase = GetProductsUseCase(catalogRepository)

    /** Сценарий получения корзины. */
    val getCartUseCase = GetCartUseCase(cartRepository)

    /** Сценарий добавления в корзину. */
    val addToCartUseCase = AddToCartUseCase(cartRepository)

    /** Сценарий изменения количества в корзине. */
    val changeCartCountUseCase = ChangeCartCountUseCase(cartRepository)

    /** Сценарий удаления позиции из корзины. */
    val removeFromCartUseCase = RemoveFromCartUseCase(cartRepository)

    /** Сценарий «добавить или убрать» для кнопки на карточке товара. */
    val toggleCartItemUseCase = ToggleCartItemUseCase(addToCartUseCase, removeFromCartUseCase, getCartUseCase)

    /** Сценарий получения проектов. */
    val getProjectsUseCase = GetProjectsUseCase(projectRepository)

    /** Сценарий создания проекта. */
    val createProjectUseCase = CreateProjectUseCase(projectRepository)

    /** Сценарий очистки корзины. */
    val clearCartUseCase = ClearCartUseCase(removeFromCartUseCase)

    /** Сценарий оформления заказа. */
    val placeOrderUseCase = PlaceOrderUseCase(orderRepository, clearCartUseCase)

    private val reminderScheduler: ReminderScheduler = AlarmReminderScheduler(appContext)

    /** Сценарий получения одного проекта. */
    val getProjectUseCase = GetProjectUseCase(projectRepository)

    /** Сценарий: пользователь работает с проектом. */
    val trackProjectActivityUseCase =
        TrackProjectActivityUseCase(reminderScheduler, settingsRepository)

    /** Сценарий: приложение вернулось на передний план. */
    val appForegroundUseCase = AppForegroundUseCase(reminderScheduler)

    /** Сценарий: приложение ушло в фон. */
    val appBackgroundUseCase = AppBackgroundUseCase(reminderScheduler, settingsRepository)

    /** Сценарий: отмена всех напоминаний. */
    val cancelRemindersUseCase = CancelRemindersUseCase(reminderScheduler)
// ---------------------------- Спринт 5 ----------------------------

    /** Аналитика. Чтобы заменить сервис, достаточно подставить здесь другую реализацию. */
    val analyticsTracker: AnalyticsTracker =
        if (BuildConfig.APPMETRICA_API_KEY.isBlank()) {
            LogcatAnalyticsTracker()
        } else {
            AppMetricaTracker(appContext, BuildConfig.APPMETRICA_API_KEY, BuildConfig.DEBUG)
        }
}