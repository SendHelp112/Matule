package com.example.matule.data.notification

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.matule.MatuleApp

/**
 * Принимает сигнал будильника и показывает нужное уведомление.
 * Уведомление не показывается, если пользователь выключил уведомления в профиле.
 */
class ReminderReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val container = (context.applicationContext as MatuleApp).container
        if (!container.settingsRepository.areNotificationsEnabled()) return

        when (intent.getStringExtra(EXTRA_KIND)) {
            KIND_APP -> NotificationHelper.showAppInactivity(context)
            KIND_PROJECT -> NotificationHelper.showProjectInactivity(
                context,
                intent.getStringExtra(EXTRA_TITLE).orEmpty()
            )
        }
    }

    companion object {
        /** Ключ в Intent: вид напоминания. */
        const val EXTRA_KIND = "kind"

        /** Ключ в Intent: название проекта. */
        const val EXTRA_TITLE = "title"

        /** Вид напоминания: давно не заходили в приложение. */
        const val KIND_APP = "app_inactivity"

        /** Вид напоминания: давно не работали над проектом. */
        const val KIND_PROJECT = "project_inactivity"
    }
}