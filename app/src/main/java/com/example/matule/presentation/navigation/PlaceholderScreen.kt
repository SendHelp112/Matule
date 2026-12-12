package com.example.matule.presentation.navigation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.uikit.components.AppButton

/**
 * Временная заглушка экрана: название и кнопки перехода на другие экраны.
 * Используется, пока настоящие экраны не готовы.
 *
 * @param title название экрана.
 * @param targets идентификаторы экранов, на которые можно перейти.
 * @param onNavigate вызывается при нажатии на кнопку, получает идентификатор экрана.
 * @param modifier модификатор для внешних настроек.
 * @param subtitle дополнительная строка под названием; если null, не показывается.
 */
@Composable
fun PlaceholderScreen(
    title: String,
    targets: List<String>,
    onNavigate: (String) -> Unit,
    modifier: Modifier = Modifier,
    subtitle: String? = null
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .systemBarsPadding()
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(text = title, style = MaterialTheme.typography.headlineMedium)
        if (subtitle != null) Text(text = subtitle)
        targets.forEach { route ->
            AppButton(text = route, onClick = { onNavigate(route) })
        }
    }
}