package com.example.matule.presentation.document

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Color
import android.graphics.pdf.PdfRenderer
import android.os.ParcelFileDescriptor
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

/**
 * PDF-документ из папки `assets`, который можно показать постранично.
 * `PdfRenderer` умеет открывать только файл, поэтому документ сначала копируется в кэш приложения.
 *
 * @property context Контекст приложения.
 * @property assetName Имя файла в папке `assets`, например `privacy_policy.pdf`.
 */
class PdfAssetDocument(
    private val context: Context,
    private val assetName: String
) {
    private val lock = Any()
    private var descriptor: ParcelFileDescriptor? = null
    private var renderer: PdfRenderer? = null
    private var closed = false

    /**
     * Открывает документ.
     *
     * @return Количество страниц.
     */
    suspend fun open(): Int = withContext(Dispatchers.IO) {
        val file = File(context.cacheDir, assetName)
        context.assets.open(assetName).use { input ->
            file.outputStream().use { output -> input.copyTo(output) }
        }
        synchronized(lock) {
            check(!closed) { "Документ уже закрыт" }
            val fd = ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY)
            descriptor = fd
            val pdfRenderer = PdfRenderer(fd)
            renderer = pdfRenderer
            pdfRenderer.pageCount
        }
    }

    /**
     * Рисует страницу в картинку заданной ширины (высота подбирается по пропорциям страницы).
     *
     * @param index Номер страницы, начиная с 0.
     * @param widthPx Ширина картинки в пикселях.
     * @return Картинка страницы или `null`, если документ уже закрыт.
     */
    suspend fun renderPage(index: Int, widthPx: Int): Bitmap? = withContext(Dispatchers.IO) {
        synchronized(lock) {
            val pdfRenderer = renderer
            if (pdfRenderer == null || closed) {
                null
            } else {
                val page = pdfRenderer.openPage(index)
                try {
                    val height = (widthPx.toFloat() * page.height / page.width).toInt()
                    val bitmap = Bitmap.createBitmap(widthPx, height, Bitmap.Config.ARGB_8888)
                    bitmap.eraseColor(Color.WHITE)
                    page.render(bitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                    bitmap
                } finally {
                    page.close()
                }
            }
        }
    }

    /** Закрывает документ и освобождает файл. */
    fun close() {
        synchronized(lock) {
            closed = true
            renderer?.close()
            renderer = null
            descriptor?.close()
            descriptor = null
        }
    }
}