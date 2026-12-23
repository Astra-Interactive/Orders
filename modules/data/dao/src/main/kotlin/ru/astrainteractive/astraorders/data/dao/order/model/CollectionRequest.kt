package ru.astrainteractive.astraorders.data.dao.order.model

import kotlin.time.Instant

data class CollectionRequest(
    val owner: OrderPlayer,
    val item: ItemKey,
    val amount: Int,
    val requestedAt: Instant
)
