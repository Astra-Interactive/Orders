package ru.astrainteractive.astraorders.data.dao.order.model

import kotlin.time.Instant

data class RefundRequest(
    val orderId: OrderId,
    val closedStatus: OrderStatus,
    val requestedAt: Instant
)
