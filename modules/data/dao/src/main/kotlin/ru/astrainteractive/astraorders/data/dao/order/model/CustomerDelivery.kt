package ru.astrainteractive.astraorders.data.dao.order.model

import java.util.UUID
import kotlin.time.Instant

data class CustomerDelivery(
    val performer: UUID,
    val customer: UUID,
    val deliveredAt: Instant
)
