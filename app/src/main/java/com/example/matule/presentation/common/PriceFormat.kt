package com.example.matule.presentation.common

import java.util.Locale

/**
 * Форматирует цену для показа: целые числа без копеек, дробные с двумя знаками, затем «₽».
 * Например, 300.0 станет «300 ₽», а 299.5 станет «299,50 ₽».
 */
fun Double.toPriceText(): String {
    val number = if (this % 1.0 == 0.0) {
        toLong().toString()
    } else {
        String.format(Locale.forLanguageTag("ru"), "%.2f", this)
    }
    return "$number ₽"
}