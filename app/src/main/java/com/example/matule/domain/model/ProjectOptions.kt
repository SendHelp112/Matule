package com.example.matule.domain.model

/**
 * Тип проекта.
 *
 * @param title название: показывается в селекте и совпадает со значением на сервере.
 */
enum class ProjectType(val title: String) {
    Sweater("Свитер"),
    Hat("Шапка"),
    Socks("Носки"),
    Scarf("Шарф")
}

/**
 * Для кого проект.
 *
 * @param title название: показывается в селекте и совпадает со значением на сервере.
 */
enum class ProjectAudience(val title: String) {
    Women("Женщинам"),
    Men("Мужчинам"),
    Kids("Детям")
}

/**
 * Категория проекта.
 *
 * @param title название: показывается в селекте и совпадает со значением на сервере.
 */
enum class ProjectCategory(val title: String) {
    Clothes("Одежда"),
    Accessories("Аксессуары")
}