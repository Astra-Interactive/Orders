package ru.astrainteractive.astraorders.gui.api.util

import ru.astrainteractive.astraorders.order.api.model.CatalogItem

fun CatalogItem.isMatching(search: String): Boolean {
    val text = search.trim()
    if (':' in text) return key.value.equals(text, ignoreCase = true)
    return englishName.contains(text, ignoreCase = true) || key.value.contains(text, ignoreCase = true)
}
