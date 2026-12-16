package com.example.matule.data.notification

import android.Manifest
import android.annotation.SuppressLint
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.pm.PackageManager
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.matule.R

/** Создание канала и показ уведомлений-напоминаний. */
object NotificationHelper {

    /** Идентификатор канала уведомлений. */
    private const val CHANNEL_ID = "reminders"

    /** Номер уведомления «вы давно не заходили». */
    private const val ID_APP = 1001

    /** Номер уведомления «вы давно не работали над проектом». */
    private const val ID_PROJECT = 1002

    /**
     * Создаёт канал уведомлений (с Android 8 без него уведомления не показываются).
     * Безопасно вызывать повторно.
     *
     * @param context контекст приложения.
     */
    fun createChannel(context: Context) {
        val channel = NotificationChannel(
            CHANNEL_ID,
            "Напоминания",
            NotificationManager.IMPORTANCE_HIGH
        ).apply { description = "Напоминания о проектах и о возвращении в приложение" }
        context.getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
    }

    /**
     * Показывает уведомление «вы давно не заходили в приложение».
     *
     * @param context контекст приложения.
     */
    fun showAppInactivity(context: Context) = show(
        context = context,
        id = ID_APP,
        title = "Matule",
        text = "Вы давно не заходили в приложение. Возвращайтесь!"
    )

    /**
     * Показывает уведомление «вы давно не работали над проектом».
     *
     * @param context контекст приложения.
     * @param projectTitle название проекта.
     */
    fun showProjectInactivity(context: Context, projectTitle: String) = show(
        context = context,
        id = ID_PROJECT,
        title = "Проект «$projectTitle»",
        text = "Вы не работали над проектом больше 3 минут. Самое время продолжить!"
    )

    /**
     * Показывает уведомление, по нажатию на которое открывается приложение.
     * Если разрешение на уведомления не выдано, ничего не делает.
     */
    @SuppressLint("MissingPermission")
    private fun show(context: Context, id: Int, title: String, text: String) {
        val granted = ContextCompat.checkSelfPermission(
            context, Manifest.permission.POST_NOTIFICATIONS
        ) == PackageManager.PERMISSION_GRANTED
        if (!granted) return

        val launchIntent = context.packageManager.getLaunchIntentForPackage(context.packageName)
            ?: return
        val tapIntent = PendingIntent.getActivity(
            context, id, launchIntent, PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(title)
            .setContentText(text)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(tapIntent)
            .setAutoCancel(true)
            .build()
        NotificationManagerCompat.from(context).notify(id, notification)
    }
}