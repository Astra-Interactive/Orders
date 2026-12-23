package ru.astrainteractive.astraorders.data.dao.order.model

import kotlin.time.Instant

data class DeliveryRequest(
    val orderId: OrderId,
    val performer: OrderPlayer,
    val amount: Int,
    val requestedAt: Instant,
    val serverPayoutLimit: PayoutLimit
) {
    data class PayoutLimit(
        val money: Money,
        val since: Instant
    )
}
