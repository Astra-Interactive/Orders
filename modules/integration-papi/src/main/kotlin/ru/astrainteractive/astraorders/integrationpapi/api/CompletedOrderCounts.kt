package ru.astrainteractive.astraorders.integrationpapi.api

import java.util.UUID

internal interface CompletedOrderCounts {
    fun countCompleted(player: UUID): Int

    fun countWeekCustomers(player: UUID): Int
}
