package com.example.matule.presentation.cart

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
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
import com.example.matule.presentation.common.ErrorSnackBar
import com.example.matule.presentation.common.toPriceText
import com.example.matule.presentation.common.toUserMessage
import com.example.uikit.components.AppButton
import com.example.uikit.components.AppCartItemCard
import com.example.uikit.components.AppHeader
import com.example.uikit.components.delete
import com.example.uikit.ui.accent
import com.example.uikit.ui.description
import com.example.uikit.ui.spacing16
import com.example.uikit.ui.spacing20
import com.example.uikit.ui.textRegular
import com.example.uikit.ui.title2ExtraBold

/** Текст уведомления после успешного оформления заказа. */
private const val ORDER_PLACED_MESSAGE = "Заказ успешно оформлен"

/**
 * Экран «Корзина».
 *
 * @param viewModel ViewModel экрана.
 * @param onBack вызывается при нажатии на «назад».
 * @param onOrderCompleted вызывается, когда уведомление об успешном заказе закрылось
 * (через 5 секунд или по крестику): нужно вернуть пользователя на «Главная».
 * @param modifier модификатор для внешних настроек.
 */
@Composable
fun CartScreen(
    viewModel: CartViewModel,
    onBack: () -> Unit,
    onOrderCompleted: () -> Unit,
    modifier: Modifier = Modifier
) {
    val state by viewModel.state.collectAsState()
    var errorMessage by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            when (event) {
                is CartEvent.ShowError -> errorMessage = event.error.toUserMessage()
            }
        }
    }

    CartContent(
        state = state,
        notice = if (state.orderPlaced) ORDER_PLACED_MESSAGE else errorMessage,
        onBack = onBack,
        onClear = viewModel::onClear,
        onRemove = viewModel::onRemove,
        onIncrement = viewModel::onIncrement,
        onDecrement = viewModel::onDecrement,
        onCheckout = viewModel::onCheckout,
        onNoticeDismiss = {
            if (state.orderPlaced) onOrderCompleted() else errorMessage = null
        },
        modifier = modifier
    )
}

/**
 * Внешний вид экрана «Корзина».
 *
 * @param state состояние экрана.
 * @param notice текст уведомления (ошибка или успешный заказ); null, если уведомления нет.
 * @param onBack вызывается при нажатии на «назад».
 * @param onClear вызывается при нажатии на иконку очистки корзины.
 * @param onRemove вызывается при нажатии на крестик позиции, получает её идентификатор.
 * @param onIncrement вызывается при нажатии на «плюс», получает идентификатор позиции.
 * @param onDecrement вызывается при нажатии на «минус», получает идентификатор позиции.
 * @param onCheckout вызывается при нажатии на «Перейти к оформлению заказа».
 * @param onNoticeDismiss вызывается, когда уведомление нужно убрать.
 * @param modifier модификатор для внешних настроек.
 */
@Composable
private fun CartContent(
    state: CartUiState,
    notice: String?,
    onBack: () -> Unit,
    onClear: () -> Unit,
    onRemove: (String) -> Unit,
    onIncrement: (String) -> Unit,
    onDecrement: (String) -> Unit,
    onCheckout: () -> Unit,
    onNoticeDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isEmpty = state.items.isEmpty()

    Box(modifier = modifier.fillMaxSize().background(Color.White)) {
        Column(modifier = Modifier.fillMaxSize().systemBarsPadding()) {
            AppHeader(
                title = "Корзина",
                onBack = onBack,
                actionIcon = if (isEmpty || state.orderPlaced) null else delete,
                onAction = onClear,
                modifier = Modifier.padding(
                    start = spacing20,
                    end = spacing20,
                    top = spacing16,
                    bottom = spacing20
                )
            )

            Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                when {
                    !isEmpty -> LazyColumn(
                        contentPadding = PaddingValues(horizontal = spacing20),
                        verticalArrangement = Arrangement.spacedBy(spacing16)
                    ) {
                        items(state.items, key = { it.id }) { item ->
                            AppCartItemCard(
                                title = item.product.title,
                                price = item.sum.toPriceText(),
                                count = item.count,
                                onRemove = { onRemove(item.id) },
                                onIncrement = { onIncrement(item.id) },
                                onDecrement = { onDecrement(item.id) }
                            )
                        }
                    }
                    state.isLoading -> CircularProgressIndicator(
                        color = accent,
                        modifier = Modifier.align(Alignment.Center)
                    )
                    else -> Text(
                        text = "Корзина пуста",
                        style = textRegular,
                        color = description,
                        modifier = Modifier.align(Alignment.Center)
                    )
                }
            }

            Column(modifier = Modifier.padding(horizontal = spacing20, vertical = spacing16)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(text = "Сумма", style = title2ExtraBold, color = Color.Black)
                    Text(
                        text = state.total.toPriceText(),
                        style = title2ExtraBold,
                        color = Color.Black
                    )
                }
                Spacer(modifier = Modifier.height(spacing20))
                AppButton(
                    text = "Перейти к оформлению заказа",
                    onClick = onCheckout,
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !isEmpty && !state.isBusy && !state.orderPlaced
                )
            }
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