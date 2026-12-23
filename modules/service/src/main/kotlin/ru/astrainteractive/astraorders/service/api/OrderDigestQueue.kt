package ru.astrainteractive.astraorders.service.api

import ru.astrainteractive.astraorders.data.dao.order.model.Order

internal interface OrderDigestQueue {
    fun enqueue(order: Order)
}
