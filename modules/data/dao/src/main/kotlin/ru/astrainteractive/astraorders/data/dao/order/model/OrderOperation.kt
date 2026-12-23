package ru.astrainteractive.astraorders.data.dao.order.model

import kotlin.time.Instant

data class OrderOperation(
    val id: OperationId,
    val kind: Kind,
    val stage: Stage,
    val orderId: OrderId?,
    val player: OrderPlayer,
    val item: ItemKey,
    val itemAmount: Int,
    val money: Money,
    val isDisputed: Boolean,
    val startedAt: Instant
) {
    enum class Kind {
        PLACEMENT,
        DELIVERY,
        REFUND,
        COLLECTION
    }

    enum class Stage {
        STARTED,
        ITEMS_TAKEN,
        FINISHED,
        REVERTED
    }
}
