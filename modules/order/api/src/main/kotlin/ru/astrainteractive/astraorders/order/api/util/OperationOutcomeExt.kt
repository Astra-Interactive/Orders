package ru.astrainteractive.astraorders.order.api.util

import ru.astrainteractive.astraorders.data.dao.order.model.OperationOutcome
import ru.astrainteractive.astraorders.data.dao.order.model.OrderOperation
import ru.astrainteractive.astraorders.data.dao.order.model.OrderStatus
import ru.astrainteractive.astraorders.order.api.model.OrderEvent

internal fun OperationOutcome.toEvents(): List<OrderEvent> {
    val changedOrder = order ?: return emptyList()
    if (operation.stage != OrderOperation.Stage.FINISHED) return emptyList()
    return when (operation.kind) {
        OrderOperation.Kind.PLACEMENT -> listOf(OrderEvent.Placed(changedOrder))
        OrderOperation.Kind.REFUND -> listOf(OrderEvent.Closed(changedOrder, operation.money))
        OrderOperation.Kind.COLLECTION -> emptyList()
        OrderOperation.Kind.DELIVERY -> buildList {
            add(OrderEvent.Delivered(changedOrder, operation))
            if (changedOrder.status == OrderStatus.COMPLETED) add(OrderEvent.Completed(changedOrder))
        }
    }
}
