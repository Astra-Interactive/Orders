package ru.astrainteractive.astraorders.gui.api.util

fun computePages(itemAmount: Int, pageSize: Int): Int {
    val pages = (itemAmount + pageSize - 1) / pageSize
    return pages.coerceAtLeast(1)
}
