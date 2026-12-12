package com.example.matule.presentation.common

import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.uikit.components.AppSnackBar
import kotlinx.coroutines.delay

/** Через сколько миллисекунд уведомление скрывается само. */
private const val SNACKBAR_DURATION_MS = 5_000L

/**
 * Уведомление об ошибке: показывается, пока [message] не `null`, скрывается через 5 секунд
 * или по нажатию на крестик.
 *
 * @param message текст уведомления; `null`, если уведомление не нужно.
 * @param onDismiss вызывается, когда уведомление нужно убрать (по таймеру или по крестику).
 * @param modifier модификатор для внешних настроек (положение на экране).
 */
@Composable
fun ErrorSnackBar(
    message: String?,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    LaunchedEffect(message) {
        if (message != null) {
            delay(SNACKBAR_DURATION_MS)
            onDismiss()
        }
    }
    if (message != null) {
        AppSnackBar(
            message = message,
            onDismiss = onDismiss,
            modifier = modifier.padding(horizontal = 20.dp, vertical = 8.dp)
        )
    }
}