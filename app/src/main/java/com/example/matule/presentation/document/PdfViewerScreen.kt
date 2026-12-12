package com.example.matule.presentation.document

import android.graphics.Bitmap
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import com.example.uikit.components.AppHeader
import com.example.uikit.ui.accent
import com.example.uikit.ui.description
import com.example.uikit.ui.textRegular

/**
 * Экран просмотра PDF-документа из папки `assets`: хэдер с кнопкой «назад» и страницы по очереди.
 *
 * @param title заголовок экрана.
 * @param assetName имя PDF-файла в папке `assets`.
 * @param onBack вызывается при нажатии на «назад».
 * @param modifier модификатор для внешних настроек.
 */
@Composable
fun PdfViewerScreen(
    title: String,
    assetName: String,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current.applicationContext
    val document = remember(assetName) { PdfAssetDocument(context, assetName) }
    var pageCount by remember { mutableIntStateOf(-1) }
    var failed by remember { mutableStateOf(false) }

    DisposableEffect(document) { onDispose { document.close() } }
    LaunchedEffect(document) {
        runCatching { document.open() }
            .onSuccess { pageCount = it }
            .onFailure { failed = true }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color.White)
            .systemBarsPadding()
    ) {
        AppHeader(
            title = title,
            onBack = onBack,
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)
        )
        BoxWithConstraints(modifier = Modifier.weight(1f).fillMaxWidth()) {
            val widthPx = with(LocalDensity.current) { maxWidth.roundToPx() }
            when {
                failed -> Text(
                    text = "Не удалось открыть документ",
                    style = textRegular,
                    color = description,
                    modifier = Modifier.align(Alignment.Center)
                )
                pageCount < 0 -> CircularProgressIndicator(
                    color = accent,
                    modifier = Modifier.align(Alignment.Center)
                )
                else -> LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(bottom = 24.dp)
                ) {
                    items(pageCount) { index ->
                        PdfPage(document = document, index = index, widthPx = widthPx)
                    }
                }
            }
        }
    }
}

/**
 * Одна страница документа: пока она рисуется, показывается индикатор загрузки.
 *
 * @param document документ.
 * @param index номер страницы, начиная с 0.
 * @param widthPx ширина страницы в пикселях.
 */
@Composable
private fun PdfPage(document: PdfAssetDocument, index: Int, widthPx: Int) {
    val bitmap by produceState<Bitmap?>(null, document, index, widthPx) {
        value = document.renderPage(index, widthPx)
    }
    val image = bitmap
    if (image != null) {
        Image(
            bitmap = image.asImageBitmap(),
            contentDescription = "Страница ${index + 1}",
            contentScale = ContentScale.FillWidth,
            modifier = Modifier.fillMaxWidth()
        )
    } else {
        Box(
            modifier = Modifier.fillMaxWidth().height(400.dp),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator(color = accent)
        }
    }
}