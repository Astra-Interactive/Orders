package ru.astrainteractive.astraorders.integrationpapi.expansion

import org.bukkit.OfflinePlayer
import ru.astrainteractive.astralibs.expansion.KPlaceholderExpansion
import ru.astrainteractive.astraorders.integrationpapi.api.CompletedOrderCounts

internal class OrdersPlaceholderExpansion(
    private val completedOrderCounts: CompletedOrderCounts
) : KPlaceholderExpansion(
    "astraorders",
    "RomanMakeev",
    "1.0.0"
) {
    override fun persist(): Boolean = true

    override fun onRequest(player: OfflinePlayer?, params: String): String? {
        if (player == null || params != COMPLETED) return null
        return completedOrderCounts.countCompleted(player.uniqueId).toString()
    }

    companion object {
        private const val COMPLETED = "completed"
    }
}
