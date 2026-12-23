package ru.astrainteractive.astraorders.gui.api.item.util

import ru.astrainteractive.astraorders.gui.api.item.model.ItemsQuery

fun createItemsQuery(): ItemsQuery {
    return ItemsQuery(
        search = null,
        category = null,
        isDescending = false,
        page = 0
    )
}
