package ru.astrainteractive.astraorders.data.dao.order.model

import kotlin.time.Duration
import kotlin.time.Instant

data class OrderPlacement(
    val customer: OrderPlayer,
    val item: ItemKey,
    val amount: Int,
    val reward: Money,
    val commission: Money,
    val createdAt: Instant,
    val expiresAt: Instant,
    val maxActiveOrders: Int,
    val cooldown: Duration
)
