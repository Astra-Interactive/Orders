package ru.astrainteractive.astraorders.order.api.api

import ru.astrainteractive.astraorders.data.dao.order.model.ItemKey
import ru.astrainteractive.astraorders.order.api.model.CatalogItem

interface ItemCatalog {
    fun loadItems(): List<CatalogItem>

    fun findItem(key: ItemKey): CatalogItem?
}
