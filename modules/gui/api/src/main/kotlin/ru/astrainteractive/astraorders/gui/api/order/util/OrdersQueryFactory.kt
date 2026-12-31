package ru.astrainteractive.astraorders.gui.api.order.util

import ru.astrainteractive.astraorders.data.dao.order.model.OrderPageRequest
import ru.astrainteractive.astraorders.gui.api.order.model.OrdersQuery

fun buildOrdersQuery(search: String?, isOwn: Boolean): OrdersQuery {
    return OrdersQuery(
        search = search,
        category = null,
        sort = OrderPageRequest.Sort.Field.CREATED_AT,
        isOwn = isOwn,
        customer = null,
        page = 0
    )
}
