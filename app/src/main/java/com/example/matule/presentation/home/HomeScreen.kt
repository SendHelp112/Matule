package com.example.matule.presentation.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.example.matule.domain.model.Product
import com.example.matule.domain.model.ProductCategory
import com.example.matule.domain.model.Promotion
import com.example.matule.presentation.common.CategoryChips
import com.example.matule.presentation.common.ErrorSnackBar
import com.example.matule.presentation.common.ProductDetailsSheet
import com.example.matule.presentation.common.toColorOrNull
import com.example.matule.presentation.common.toPriceText
import com.example.matule.presentation.common.toUserMessage
import com.example.uikit.components.AppProductCard
import com.example.uikit.components.AppPromoCard
import com.example.uikit.components.AppSearchField
import com.example.uikit.ui.accent
import com.example.uikit.ui.accentInactive
import com.example.uikit.ui.description
import com.example.uikit.ui.spacing12
import com.example.uikit.ui.spacing16
import com.example.uikit.ui.spacing20
import com.example.uikit.ui.spacing24
import com.example.uikit.ui.textRegular
import com.example.uikit.ui.title3Regular

/**
 * Экран «Главная»: поиск, акции и новости, каталог описаний с фильтром по категории.
 *
 * @param viewModel ViewModel экрана.
 * @param onSearchClick вызывается при нажатии на поиск (открывает Каталог).
 * @param modifier модификатор для внешних настроек.
 */
@Composable
fun HomeScreen(
    viewModel: HomeViewModel,
    onSearchClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val state by viewModel.state.collectAsState()
    var errorMessage by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            when (event) {
                is HomeEvent.ShowError -> errorMessage = event.error.toUserMessage()
            }
        }
    }

    HomeContent(
        state = state,
        errorMessage = errorMessage,
        onSearchClick = onSearchClick,
        onCategorySelect = viewModel::onCategoryChange,
        onProductClick = viewModel::onProductClick,
        onToggleCart = viewModel::onToggleCart,
        onToggleSelected = viewModel::onToggleSelected,
        onSheetDismiss = viewModel::onSheetDismiss,
        onErrorDismiss = { errorMessage = null },
        modifier = modifier
    )
}

/**
 * Внешний вид экрана «Главная».
 *
 * @param state состояние экрана.
 * @param errorMessage текст уведомления об ошибке; null, если уведомления нет.
 * @param onSearchClick вызывается при нажатии на поиск.
 * @param onCategorySelect вызывается при выборе чипа категории.
 * @param onProductClick вызывается при нажатии на карточку (открывает шторку).
 * @param onToggleCart вызывается при нажатии на кнопку «Добавить / Убрать» на карточке.
 * @param onToggleSelected вызывается при нажатии на кнопку в шторке.
 * @param onSheetDismiss вызывается при закрытии шторки.
 * @param onErrorDismiss вызывается, когда уведомление нужно убрать.
 * @param modifier модификатор для внешних настроек.
 */
@Composable
private fun HomeContent(
    state: HomeUiState,
    errorMessage: String?,
    onSearchClick: () -> Unit,
    onCategorySelect: (ProductCategory) -> Unit,
    onProductClick: (Product) -> Unit,
    onToggleCart: (Product) -> Unit,
    onToggleSelected: () -> Unit,
    onSheetDismiss: () -> Unit,
    onErrorDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier.fillMaxSize().background(Color.White)) {
        LazyColumn(
            modifier = Modifier.fillMaxSize().statusBarsPadding(),
            contentPadding = PaddingValues(top = spacing16, bottom = spacing24),
            verticalArrangement = Arrangement.spacedBy(spacing12)
        ) {
            item {
                SearchStub(
                    onClick = onSearchClick,
                    modifier = Modifier.padding(horizontal = spacing20)
                )
            }
            if (state.promotions.isNotEmpty()) {
                item {
                    Spacer(modifier = Modifier.height(8.dp))
                    SectionTitle("Акции и новости")
                }
                item { PromotionsRow(state.promotions) }
            }
            item {
                Spacer(modifier = Modifier.height(spacing12))
                SectionTitle("Каталог описаний")
            }
            item { CategoryChips(selected = state.category, onSelect = onCategorySelect) }

            when {
                state.products.isNotEmpty() -> items(state.products, key = { it.id }) { product ->
                    AppProductCard(
                        title = product.title,
                        category = product.type,
                        price = product.price.toPriceText(),
                        inCart = state.isInCart(product.id),
                        onButtonClick = { onToggleCart(product) },
                        modifier = Modifier
                            .padding(horizontal = spacing20)
                            .clickable { onProductClick(product) }
                    )
                }
                state.isLoading -> item {
                    Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = accent)
                    }
                }
                else -> item {
                    Text(
                        text = "Ничего не найдено",
                        style = textRegular,
                        color = description,
                        modifier = Modifier.padding(horizontal = spacing20)
                    )
                }
            }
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

/**
 * Поле поиска, которое на Главной только открывает Каталог: ввод в нём недоступен.
 *
 * @param onClick вызывается при нажатии на поле.
 * @param modifier модификатор для внешних настроек.
 */
@Composable
private fun SearchStub(onClick: () -> Unit, modifier: Modifier = Modifier) {
    Box(modifier = modifier) {
        AppSearchField(
            value = "",
            onValueChange = {},
            placeholderText = "Искать описания"
        )
        // Прозрачный слой сверху перехватывает нажатие, поле не получает фокус.
        Box(modifier = Modifier.matchParentSize().clickable(onClick = onClick))
    }
}

/**
 * Серый заголовок раздела («Акции и новости», «Каталог описаний»).
 *
 * @param text текст заголовка.
 */
@Composable
private fun SectionTitle(text: String) {
    Text(
        text = text,
        style = title3Regular,
        color = description,
        modifier = Modifier.padding(horizontal = spacing20)
    )
}

/**
 * Горизонтальная лента акций. Ширина карточки зависит от ширины экрана.
 *
 * @param promotions акции для показа.
 */
@Composable
private fun PromotionsRow(promotions: List<Promotion>) {
    LazyRow(
        horizontalArrangement = Arrangement.spacedBy(spacing12),
        contentPadding = PaddingValues(horizontal = spacing20)
    ) {
        items(promotions, key = { it.id }) { promotion ->
            AppPromoCard(
                title = promotion.title,
                price = promotion.price?.toPriceText().orEmpty(),
                colorStart = promotion.colorStart?.toColorOrNull() ?: accent,
                colorEnd = promotion.colorEnd?.toColorOrNull() ?: accentInactive,
                modifier = Modifier.fillParentMaxWidth(0.72f),
                image = {
                    promotion.imageUrl?.let { url ->
                        AsyncImage(
                            model = url,
                            contentDescription = null,
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }
            )
        }
    }
}