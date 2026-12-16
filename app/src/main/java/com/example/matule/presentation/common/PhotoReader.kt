package com.example.matule.presentation.common

import android.content.Context
import android.graphics.Bitmap
import android.graphics.ImageDecoder
import android.net.Uri
import com.example.matule.domain.model.ProjectPhoto
import java.io.ByteArrayOutputStream
import kotlin.math.max
import kotlin.math.roundToInt

/**
 * Читает фото по адресу из галереи или камеры, поворачивает его по метаданным,
 * уменьшает и сжимает в JPEG, чтобы файл гарантированно уложился в ограничения сервера.
 * Блокирует поток: вызывать нужно не из главного потока.
 */
object PhotoReader {

    /** Длинная сторона итогового фото в пикселях. */
    private const val MAX_SIDE = 1600

    /** Качество JPEG (0–100). */
    private const val JPEG_QUALITY = 85

    /**
     * Читает и подготавливает фото.
     *
     * @param context контекст для доступа к файлу.
     * @param uri адрес изображения.
     * @return фото для отправки или null, если файл не удалось прочитать.
     */
    fun read(context: Context, uri: Uri): ProjectPhoto? = try {
        val source = ImageDecoder.createSource(context.contentResolver, uri)
        val bitmap = ImageDecoder.decodeBitmap(source) { decoder, info, _ ->
            decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
            val longest = max(info.size.width, info.size.height)
            if (longest > MAX_SIDE) {
                val scale = MAX_SIDE.toFloat() / longest
                decoder.setTargetSize(
                    (info.size.width * scale).roundToInt().coerceAtLeast(1),
                    (info.size.height * scale).roundToInt().coerceAtLeast(1)
                )
            }
        }
        val output = ByteArrayOutputStream()
        bitmap.compress(Bitmap.CompressFormat.JPEG, JPEG_QUALITY, output)
        bitmap.recycle()
        ProjectPhoto(
            fileName = "project_photo.jpg",
            mimeType = "image/jpeg",
            bytes = output.toByteArray()
        )
    } catch (e: Exception) {
        null
    }
}