package com.example.matule.presentation.common

import androidx.compose.ui.graphics.Color

/**
 * Преобразует HEX-строку (`#8EDDE8` или короткую `#8DE`) в цвет.
 * Возвращает null, если строка не похожа на цвет.
 */
fun String.toColorOrNull(): Color? {
    val hex = removePrefix("#")
    val full = when (hex.length) {
        3 -> hex.map { "$it$it" }.joinToString("")
        6 -> hex
        else -> return null
    }
    return full.toLongOrNull(16)?.let { Color(0xFF000000 or it) }
}