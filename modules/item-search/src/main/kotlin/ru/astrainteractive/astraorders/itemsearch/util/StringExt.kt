package ru.astrainteractive.astraorders.itemsearch.util

internal fun String.containsName(query: String): Boolean {
    val name = replace('ё', 'е').replace('Ё', 'Е')
    return name.contains(query.replace('ё', 'е').replace('Ё', 'Е'), ignoreCase = true)
}
