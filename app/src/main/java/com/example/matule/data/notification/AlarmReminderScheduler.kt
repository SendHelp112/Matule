package com.example.matule.data.notification

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.SystemClock
import com.example.matule.domain.service.ReminderScheduler

/**
 * Реализация [ReminderScheduler] на системном будильнике [AlarmManager].
 * Будильник живёт отдельно от приложения и срабатывает, даже если процесс выгружен.
 * Если у приложения есть право на точные будильники, время срабатывания точнее;
 * иначе система может немного сдвинуть его.
 *
 * @param context контекст приложения.
 */
class AlarmReminderScheduler(private val context: Context) : ReminderScheduler {

    private val alarmManager = context.getSystemService(AlarmManager::class.java)

    override fun scheduleProjectInactivity(projectTitle: String, delayMs: Long) =
        schedule(ReminderReceiver.KIND_PROJECT, projectTitle, delayMs)

    override fun cancelProjectInactivity() = cancel(ReminderReceiver.KIND_PROJECT)

    override fun scheduleAppInactivity(delayMs: Long) =
        schedule(ReminderReceiver.KIND_APP, null, delayMs)

    override fun cancelAppInactivity() = cancel(ReminderReceiver.KIND_APP)

    /**
     * Ставит будильник; тот же вид напоминания заменяет прежний.
     *
     * @param kind вид напоминания.
     * @param title название проекта для текста уведомления; null для напоминания о приложении.
     * @param delayMs через сколько миллисекунд сработать.
     */
    private fun schedule(kind: String, title: String?, delayMs: Long) {
        val pending = pendingIntent(kind, title, PendingIntent.FLAG_UPDATE_CURRENT) ?: return
        val triggerAt = SystemClock.elapsedRealtime() + delayMs
        if (alarmManager.canScheduleExactAlarms()) {
            alarmManager.setExactAndAllowWhileIdle(
                AlarmManager.ELAPSED_REALTIME_WAKEUP, triggerAt, pending
            )
        } else {
            alarmManager.setAndAllowWhileIdle(
                AlarmManager.ELAPSED_REALTIME_WAKEUP, triggerAt, pending
            )
        }
    }

    /**
     * Отменяет будильник, если он стоит.
     *
     * @param kind вид напоминания.
     */
    private fun cancel(kind: String) {
        pendingIntent(kind, null, PendingIntent.FLAG_NO_CREATE)?.let {
            alarmManager.cancel(it)
            it.cancel()
        }
    }

    /**
     * Собирает PendingIntent для вида напоминания. Номер запроса разный для видов,
     * поэтому два напоминания не мешают друг другу.
     */
    private fun pendingIntent(kind: String, title: String?, flag: Int): PendingIntent? {
        val intent = Intent(context, ReminderReceiver::class.java).apply {
            action = kind
            putExtra(ReminderReceiver.EXTRA_KIND, kind)
            title?.let { putExtra(ReminderReceiver.EXTRA_TITLE, it) }
        }
        val requestCode = if (kind == ReminderReceiver.KIND_APP) 1 else 2
        return PendingIntent.getBroadcast(
            context, requestCode, intent, flag or PendingIntent.FLAG_IMMUTABLE
        )
    }
}