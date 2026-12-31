package ru.astrainteractive.astraorders.gui.api.order.model

import ru.astrainteractive.astraorders.data.dao.order.model.OrderPageRequest
import ru.astrainteractive.astraorders.data.dao.order.model.OrderPlayer
import ru.astrainteractive.astraorders.order.api.model.CatalogItem

data class OrdersQuery(
    val search: String?,
    val category: CatalogItem.Category?,
    val sort: OrderPageRequest.Sort.Field,
    val isOwn: Boolean,
    val customer: OrderPlayer?,
    val page: Int
)
