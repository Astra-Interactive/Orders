package ru.astrainteractive.astraorders.gui.api.util

import ru.astrainteractive.astraorders.order.api.model.CatalogItem

fun CatalogItem.isMatching(search: String, localizedName: String?): Boolean {
    val text = search.trim()
    if (':' in text) return key.value.equals(text, ignoreCase = true)
    if (englishName.contains(text, ignoreCase = true) || key.value.contains(text, ignoreCase = true)) return true
    val plainName = localizedName?.replace('ё', 'е')?.replace('Ё', 'Е') ?: return false
    return plainName.contains(text.replace('ё', 'е').replace('Ё', 'Е'), ignoreCase = true)
}
