package ru.astrainteractive.astraorders.itemsearch.util

import ru.astrainteractive.astraorders.itemsearch.model.SearchItem

private fun Map<String, String>.selectNames(prefix: String): Map<String, String> {
    return filterKeys { key -> key.startsWith(prefix) && '.' !in key.removePrefix(prefix) }
        .mapKeys { (key, _) -> key.removePrefix(prefix) }
}

internal fun Map<String, String>.toSearchItems(): List<SearchItem> {
    val names = selectNames("block.minecraft.") + selectNames("item.minecraft.")
    return names.map { (id, name) -> SearchItem(key = "minecraft:$id", name = name) }
}
