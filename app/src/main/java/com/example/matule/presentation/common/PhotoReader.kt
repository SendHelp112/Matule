package com.example.matule.presentation.common

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import com.example.matule.domain.model.ProjectPhoto
import java.io.ByteArrayOutputStream
import kotlin.math.max

/**
 * Читает фото по адресу из галереи или камеры, уменьшает его и сжимает в JPEG,
 * чтобы файл гарантированно уложился в ограничения сервера.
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
    fun read(context: Context, uri: Uri): ProjectPhoto? {
        val resolver = context.contentResolver

        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null

        var sample = 1
        while (max(bounds.outWidth, bounds.outHeight) / sample > MAX_SIDE) sample *= 2

        val options = BitmapFactory.Options().apply { inSampleSize = sample }
        val bitmap = resolver.openInputStream(uri)?.use {
            BitmapFactory.decodeStream(it, null, options)
        } ?: return null

        val output = ByteArrayOutputStream()
        bitmap.compress(Bitmap.CompressFormat.JPEG, JPEG_QUALITY, output)
        bitmap.recycle()
        return ProjectPhoto(
            fileName = "project_photo.jpg",
            mimeType = "image/jpeg",
            bytes = output.toByteArray()
        )
    }
}