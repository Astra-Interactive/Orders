package ru.astrainteractive.astraorders.data.dao.order.util

import ru.astrainteractive.astraorders.data.dao.order.model.DeliveryRequest
import ru.astrainteractive.astraorders.data.dao.order.model.Order
import ru.astrainteractive.astraorders.data.dao.order.model.OrderStorageError

fun findDeliveryRefusal(order: Order, request: DeliveryRequest): OrderStorageError? {
    return when {
        !order.isOpenAt(request.requestedAt) -> OrderStorageError.OrderNotActive()
        order.isOwnedBy(request.performer.uuid) -> OrderStorageError.OwnOrder()
        order.computeRemainingAmount() == 0 -> OrderStorageError.OrderFull()
        else -> null
    }
}
