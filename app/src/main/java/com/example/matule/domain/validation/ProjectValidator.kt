package com.example.matule.domain.validation

import java.net.URI
import java.net.URISyntaxException
import java.time.DateTimeException
import java.time.LocalDate

/** Правила проверки полей проекта. Не зависят от Android и экрана. */
object ProjectValidator {

    /** Допустимый диапазон годов для дат проекта. */
    private val years = 2000..2100

    /**
     * Разбирает дату из восьми цифр `ддммгггг`.
     *
     * @param digits строка из восьми цифр, например `26112026`.
     * @return дата или null, если цифр не восемь, дата не существует или год вне допустимого диапазона.
     */
    fun parseDate(digits: String): LocalDate? {
        if (digits.length != 8 || !digits.all { it.isDigit() }) return null
        val year = digits.substring(4, 8).toInt()
        if (year !in years) return null
        return try {
            LocalDate.of(year, digits.substring(2, 4).toInt(), digits.substring(0, 2).toInt())
        } catch (e: DateTimeException) {
            null
        }
    }

    /**
     * Приводит ссылку к полному виду: без схемы дописывает `https://`.
     *
     * @param input ссылка, введённая пользователем, например `example.com`.
     * @return полная ссылка или null, если введена не ссылка.
     */
    fun normalizeUrl(input: String): String? {
        val trimmed = input.trim()
        if (trimmed.isEmpty() || trimmed.any { it.isWhitespace() }) return null
        val withScheme = if (trimmed.contains("://")) trimmed else "https://$trimmed"
        val uri = try {
            URI(withScheme)
        } catch (e: URISyntaxException) {
            return null
        }
        val host = uri.host ?: return null
        val schemeOk = uri.scheme == "http" || uri.scheme == "https"
        val hostOk = host.contains('.') && !host.startsWith('.') && !host.endsWith('.')
        return if (schemeOk && hostOk) withScheme else null
    }
}