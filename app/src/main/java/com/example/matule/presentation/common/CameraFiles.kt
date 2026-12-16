package com.example.matule.presentation.common

import android.content.Context
import android.net.Uri
import androidx.core.content.FileProvider
import java.io.File

/**
 * Временные файлы для снимков камеры. Камера записывает снимок в файл по адресу,
 * который выдаёт [FileProvider], после чего приложение читает его и файл удаляется.
 */
object CameraFiles {

    /** Папка внутри кэша приложения (совпадает с `path` в `res/xml/file_paths.xml`). */
    private const val DIR = "photos"

    /**
     * Создаёт пустой временный файл и возвращает адрес для камеры.
     * Старые временные снимки при этом удаляются.
     *
     * @param context контекст приложения.
     */
    fun newPhotoUri(context: Context): Uri {
        clear(context)
        val dir = File(context.cacheDir, DIR).apply { mkdirs() }
        val file = File.createTempFile("camera_", ".jpg", dir)
        return FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
    }

    /**
     * Удаляет все временные снимки.
     *
     * @param context контекст приложения.
     */
    fun clear(context: Context) {
        File(context.cacheDir, DIR).listFiles()?.forEach { it.delete() }
    }
}