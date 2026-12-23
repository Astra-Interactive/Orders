package ru.astrainteractive.astraorders.integrationpapi.api

import java.util.UUID

internal interface CompletedOrderCounts {
    fun findCount(player: UUID): Int
}
