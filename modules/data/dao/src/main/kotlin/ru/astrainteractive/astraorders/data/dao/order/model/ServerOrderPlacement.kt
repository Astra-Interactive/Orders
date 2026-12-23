package ru.astrainteractive.astraorders.data.dao.order.model

import kotlin.time.Instant

data class ServerOrderPlacement(
    val key: ServerOrderKey,
    val item: ItemKey,
    val amount: Int,
    val reward: Money,
    val createdAt: Instant,
    val expiresAt: Instant
)
