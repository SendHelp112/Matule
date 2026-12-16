package com.example.matule.presentation.common

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.example.uikit.components.AppBottomSheet
import com.example.uikit.components.AppButton
import com.example.uikit.components.AppButtonStyle
import com.example.uikit.ui.spacing12
import com.example.uikit.ui.spacing16

/**
 * Шторка выбора источника фото: галерея или камера.
 *
 * @param onGalleryClick вызывается при выборе «Выбрать из галереи».
 * @param onCameraClick вызывается при выборе «Сделать фото».
 * @param onDismiss вызывается при закрытии шторки.
 */
@Composable
fun PhotoSourceSheet(
    onGalleryClick: () -> Unit,
    onCameraClick: () -> Unit,
    onDismiss: () -> Unit
) {
    AppBottomSheet(onDismiss = onDismiss, title = "Добавить фото") {
        AppButton(
            text = "Выбрать из галереи",
            onClick = onGalleryClick,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(spacing12))
        AppButton(
            text = "Сделать фото",
            onClick = onCameraClick,
            style = AppButtonStyle.Outlined,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(spacing16))
    }
}