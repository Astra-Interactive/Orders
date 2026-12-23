package ru.astrainteractive.astraorders.order.api.model

import ru.astrainteractive.astraorders.data.dao.order.model.Money
import ru.astrainteractive.astraorders.data.dao.order.model.Order
import ru.astrainteractive.astraorders.data.dao.order.model.OrderOperation

sealed interface OrderEvent {
    val order: Order

    data class Placed(override val order: Order) : OrderEvent
    data class Delivered(override val order: Order, val operation: OrderOperation) : OrderEvent
    data class Completed(override val order: Order) : OrderEvent
    data class Closed(override val order: Order, val refund: Money) : OrderEvent
}
