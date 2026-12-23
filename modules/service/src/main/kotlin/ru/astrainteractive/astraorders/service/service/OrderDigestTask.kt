package ru.astrainteractive.astraorders.service.service

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.getAndUpdate
import kotlinx.coroutines.flow.update
import ru.astrainteractive.astralibs.service.ServiceTask
import ru.astrainteractive.astraorders.core.settings.model.PluginConfig
import ru.astrainteractive.astraorders.data.dao.order.model.Order
import ru.astrainteractive.astraorders.data.dao.order.model.OrderCustomer
import ru.astrainteractive.astraorders.data.dao.order.util.toText
import ru.astrainteractive.astraorders.order.api.api.ItemCatalog
import ru.astrainteractive.astraorders.order.api.api.ServerConsole
import ru.astrainteractive.astraorders.service.api.OrderDigestQueue
import ru.astrainteractive.klibs.kstorage.api.CachedKrate
import ru.astrainteractive.klibs.kstorage.api.getValue

internal class OrderDigestTask(
    private val itemCatalog: ItemCatalog,
    private val serverConsole: ServerConsole,
    configKrate: CachedKrate<PluginConfig>
) : OrderDigestQueue,
    ServiceTask {
    private val config by configKrate
    private val pendingOrders = MutableStateFlow<List<Order>>(emptyList())

    private fun toLine(order: Order): String {
        val customerName = when (val customer = order.customer) {
            is OrderCustomer.Player -> customer.player.name
            is OrderCustomer.Server -> customer.key.value
        }
        return config.digest.line
            .replace("%item%", itemCatalog.findItem(order.item)?.englishName ?: order.item.value)
            .replace("%amount%", "${order.amount}")
            .replace("%reward%", order.reward.toText())
            .replace("%customer%", customerName)
    }

    override fun enqueue(order: Order) {
        if (!config.digest.isEnabled) return
        pendingOrders.update { orders -> orders + order }
    }

    override suspend fun execute() {
        val digest = config.digest
        val orders = pendingOrders.getAndUpdate { emptyList() }
        if (orders.isEmpty()) return
        val lines = orders.takeLast(digest.maxLines).map(::toLine)
        val hiddenAmount = orders.size - lines.size
        val summary = if (hiddenAmount > 0) lines + "+$hiddenAmount" else lines
        val text = summary.joinToString(digest.separator)
        serverConsole.execute(digest.commands.map { command -> command.replace("%orders%", text) })
    }
}
