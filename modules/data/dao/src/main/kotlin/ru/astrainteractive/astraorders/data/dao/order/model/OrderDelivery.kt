package ru.astrainteractive.astraorders.data.dao.order.model

import kotlin.time.Instant

data class OrderDelivery(
    val id: DeliveryId,
    val orderId: OrderId,
    val performer: OrderPlayer,
    val item: ItemKey,
    val amount: Int,
    val paid: Money,
    val deliveredAt: Instant
)
