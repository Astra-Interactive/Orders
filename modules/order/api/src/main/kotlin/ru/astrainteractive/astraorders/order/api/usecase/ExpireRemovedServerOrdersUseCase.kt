package ru.astrainteractive.astraorders.order.api.usecase

import ru.astrainteractive.astraorders.core.settings.model.PluginConfig
import ru.astrainteractive.astraorders.data.dao.order.api.OrderRepository
import ru.astrainteractive.astraorders.data.dao.order.model.Order
import ru.astrainteractive.astraorders.data.dao.order.model.OrderCustomer
import ru.astrainteractive.astraorders.data.dao.order.model.OrderStatus
import ru.astrainteractive.klibs.kstorage.api.CachedKrate
import ru.astrainteractive.klibs.kstorage.api.getValue
import ru.astrainteractive.klibs.mikro.core.logging.JUtiltLogger
import ru.astrainteractive.klibs.mikro.core.logging.Logger
import ru.astrainteractive.klibs.mikro.core.util.tryCast

internal class ExpireRemovedServerOrdersUseCase(
    private val orderRepository: OrderRepository,
    configKrate: CachedKrate<PluginConfig>
) : Logger by JUtiltLogger("AstraOrders-ExpireRemovedServerOrdersUseCase").withoutParentHandlers() {
    private val config by configKrate

    suspend operator fun invoke(latestOrders: List<Order>) {
        val configuredIds = config.serverOrders.orders.map(PluginConfig.ServerOrder::id)
        latestOrders
            .filter { order -> order.status == OrderStatus.ACTIVE }
            .filter { order -> order.customer.tryCast<OrderCustomer.Server>()?.key?.value !in configuredIds }
            .forEach { order ->
                orderRepository.expireServerOrder(order.id)
                    .onFailure { t -> warn { "#invoke order ${order.id.value}: ${t.message}" } }
            }
    }
}
