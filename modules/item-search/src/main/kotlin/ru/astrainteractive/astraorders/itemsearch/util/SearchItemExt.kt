package ru.astrainteractive.astraorders.itemsearch.util

import ru.astrainteractive.astraorders.itemsearch.model.SearchItem

internal fun SearchItem.hasKey(query: String): Boolean {
    return key.equals(query.trim(), ignoreCase = true)
}

internal fun SearchItem.hasMaterial(query: String): Boolean {
    val material = key.substringAfter(':').replace('_', ' ')
    return material.containsName(query.trim().replace('_', ' '))
}

internal fun SearchItem.hasName(query: String): Boolean {
    return name.containsName(query.trim())
}
