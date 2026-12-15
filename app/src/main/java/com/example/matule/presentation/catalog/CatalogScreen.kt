package com.example.matule.presentation.catalog

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Icon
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import com.example.matule.domain.model.Product
import com.example.matule.domain.model.ProductCategory
import com.example.matule.presentation.common.CategoryChips
import com.example.matule.presentation.common.ErrorSnackBar
import com.example.matule.presentation.common.ProductDetailsSheet
import com.example.matule.presentation.common.productItems
import com.example.matule.presentation.common.toPriceText
import com.example.matule.presentation.common.toUserMessage
import com.example.uikit.components.AppCartButton
import com.example.uikit.components.AppSearchField
import com.example.uikit.components.tabProfile
import com.example.uikit.ui.spacing12
import com.example.uikit.ui.spacing16
import com.example.uikit.ui.spacing20

/** Высота, которую занимает кнопка «В корзину» с отступами: список прокручивается выше неё. */
private val CartButtonSpace = 88.dp

/**
 * Экран «Каталог».
 *
 * @param viewModel ViewModel экрана.
 * @param onOpenCart вызывается при нажатии на кнопку «В корзину».
 * @param onOpenProfile вызывается при нажатии на иконку профиля.
 * @param modifier модификатор для внешних настроек.
 */
@Composable
fun CatalogScreen(
    viewModel: CatalogViewModel,
    onOpenCart: () -> Unit,
    onOpenProfile: () -> Unit,
    modifier: Modifier = Modifier
) {
    val state by viewModel.state.collectAsState()
    var errorMessage by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            when (event) {
                is CatalogEvent.ShowError -> errorMessage = event.error.toUserMessage()
            }
        }
    }

    // Срабатывает и при первом открытии, и при возврате (например, из корзины).
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { viewModel.refreshCart() }

    CatalogContent(
        state = state,
        errorMessage = errorMessage,
        onQueryChange = viewModel::onQueryChange,
        onCategorySelect = viewModel::onCategoryChange,
        onProductClick = viewModel::onProductClick,
        onToggleCart = viewModel::onToggleCart,
        onToggleSelected = viewModel::onToggleSelected,
        onSheetDismiss = viewModel::onSheetDismiss,
        onOpenCart = onOpenCart,
        onOpenProfile = onOpenProfile,
        onErrorDismiss = { errorMessage = null },
        modifier = modifier
    )
}

/**
 * Внешний вид экрана «Каталог».
 *
 * @param state состояние экрана.
 * @param errorMessage текст уведомления об ошибке; null, если уведомления нет.
 * @param onQueryChange вызывается при изменении текста поиска.
 * @param onCategorySelect вызывается при выборе чипа категории.
 * @param onProductClick вызывается при нажатии на карточку (открывает шторку).
 * @param onToggleCart вызывается при нажатии на кнопку «Добавить / Убрать» на карточке.
 * @param onToggleSelected вызывается при нажатии на кнопку в шторке.
 * @param onSheetDismiss вызывается при закрытии шторки.
 * @param onOpenCart вызывается при нажатии на «В корзину».
 * @param onOpenProfile вызывается при нажатии на иконку профиля.
 * @param onErrorDismiss вызывается, когда уведомление нужно убрать.
 * @param modifier модификатор для внешних настроек.
 */
@Composable
private fun CatalogContent(
    state: CatalogUiState,
    errorMessage: String?,
    onQueryChange: (String) -> Unit,
    onCategorySelect: (ProductCategory) -> Unit,
    onProductClick: (Product) -> Unit,
    onToggleCart: (Product) -> Unit,
    onToggleSelected: () -> Unit,
    onSheetDismiss: () -> Unit,
    onOpenCart: () -> Unit,
    onOpenProfile: () -> Unit,
    onErrorDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val hasCart = state.cart.isNotEmpty()

    Box(modifier = modifier.fillMaxSize().background(Color.White)) {
        Column(modifier = Modifier.fillMaxSize().statusBarsPadding()) {
            Row(
                modifier = Modifier.padding(start = spacing20, end = spacing20, top = spacing16),
                verticalAlignment = Alignment.CenterVertically
            ) {
                AppSearchField(
                    value = state.query,
                    onValueChange = onQueryChange,
                    modifier = Modifier.weight(1f),
                    placeholderText = "Искать описания"
                )
                Spacer(modifier = Modifier.width(spacing16))
                Icon(
                    painter = painterResource(tabProfile),
                    contentDescription = "Профиль",
                    tint = Color.Black,
                    modifier = Modifier
                        .size(32.dp)
                        .clickable(onClick = onOpenProfile)
                )
            }
            Spacer(modifier = Modifier.height(spacing16))
            CategoryChips(selected = state.category, onSelect = onCategorySelect)
            Spacer(modifier = Modifier.height(spacing12))

            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(
                    bottom = if (hasCart) CartButtonSpace else spacing20
                ),
                verticalArrangement = Arrangement.spacedBy(spacing12)
            ) {
                productItems(
                    products = state.products,
                    isLoading = state.isLoading,
                    isInCart = state::isInCart,
                    onProductClick = onProductClick,
                    onToggleCart = onToggleCart
                )
            }
        }

        if (hasCart) {
            AppCartButton(
                price = state.cartTotal.toPriceText(),
                onClick = onOpenCart,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(horizontal = spacing20, vertical = spacing16)
            )
        }

        state.selectedProduct?.let { product ->
            ProductDetailsSheet(
                product = product,
                inCart = state.isInCart(product.id),
                onToggleCart = onToggleSelected,
                onDismiss = onSheetDismiss
            )
        }

        ErrorSnackBar(
            message = errorMessage,
            onDismiss = onErrorDismiss,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .systemBarsPadding()
        )
    }
}