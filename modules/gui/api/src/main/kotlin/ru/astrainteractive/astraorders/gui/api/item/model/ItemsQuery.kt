package ru.astrainteractive.astraorders.gui.api.item.model

import ru.astrainteractive.astraorders.order.api.model.CatalogItem

data class ItemsQuery(
    val search: String?,
    val category: CatalogItem.Category?,
    val isDescending: Boolean,
    val page: Int
)
