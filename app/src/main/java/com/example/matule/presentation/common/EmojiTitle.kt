package com.example.matule.presentation.common

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.uikit.ui.title2ExtraBold

/**
 * Заголовок экрана со смайликом слева.
 *
 * @param emoji смайлик.
 * @param title текст заголовка.
 * @param modifier модификатор для внешних настроек.
 */
@Composable
fun EmojiTitle(
    emoji: String,
    title: String,
    modifier: Modifier = Modifier
) {
    Row(modifier = modifier, verticalAlignment = Alignment.CenterVertically) {
        Text(text = emoji, fontSize = 28.sp)
        Spacer(modifier = Modifier.width(12.dp))
        Text(text = title, style = title2ExtraBold, color = Color.Black)
    }
}