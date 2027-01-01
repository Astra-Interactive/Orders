package ru.astrainteractive.astraorders.order.bukkit.util

import ru.astrainteractive.astraorders.itemsearch.model.SearchItem
import ru.astrainteractive.astraorders.order.api.model.CatalogItem

internal fun CatalogItem.toSearchItem(): SearchItem {
    return SearchItem(
        key = key.value,
        englishName = englishName,
        translationKey = translationKey
    )
}
