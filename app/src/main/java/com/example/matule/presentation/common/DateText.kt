package com.example.matule.presentation.common

import java.time.LocalDate
import java.time.temporal.ChronoUnit
import java.time.format.DateTimeFormatter

/**
 * Подпись «сколько времени прошло с этой даты»: «Прошло 2 дня», «Начато сегодня»
 * или «Начало через 3 дня», если дата в будущем.
 *
 * @param today сегодняшняя дата (по умолчанию текущая; параметр нужен для проверок).
 */
fun LocalDate.toElapsedText(today: LocalDate = LocalDate.now()): String {
    val days = ChronoUnit.DAYS.between(this, today)
    return when {
        days < 0 -> "Начало через ${-days} ${pluralDays(-days)}"
        days == 0L -> "Начато сегодня"
        else -> "Прошло $days ${pluralDays(days)}"
    }
}

/** Правильная форма слова «день» для числа [count]: день, дня, дней. */
private fun pluralDays(count: Long): String {
    val mod100 = count % 100
    val mod10 = count % 10
    return when {
        mod100 in 11..14 -> "дней"
        mod10 == 1L -> "день"
        mod10 in 2..4 -> "дня"
        else -> "дней"
    }
}

private val displayFormatter = DateTimeFormatter.ofPattern("dd.MM.yyyy")

/** Дата в виде `26.11.2026` для показа на экране. */
fun LocalDate.toDisplayText(): String = format(displayFormatter)
