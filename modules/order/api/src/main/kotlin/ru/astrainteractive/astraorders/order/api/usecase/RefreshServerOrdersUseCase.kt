package ru.astrainteractive.astraorders.order.api.usecase

import ru.astrainteractive.astraorders.core.settings.model.PluginConfig
import ru.astrainteractive.astraorders.data.dao.order.api.OrderRepository
import ru.astrainteractive.astraorders.data.dao.order.model.OrderCustomer
import ru.astrainteractive.astraorders.order.api.util.isRenewableAt
import ru.astrainteractive.klibs.kstorage.api.CachedKrate
import ru.astrainteractive.klibs.kstorage.api.getValue
import ru.astrainteractive.klibs.mikro.core.logging.JUtiltLogger
import ru.astrainteractive.klibs.mikro.core.logging.Logger
import ru.astrainteractive.klibs.mikro.core.util.tryCast
import kotlin.time.Clock

class RefreshServerOrdersUseCase internal constructor(
    private val orderRepository: OrderRepository,
    private val expireRemovedServerOrdersUseCase: ExpireRemovedServerOrdersUseCase,
    private val renewServerOrderUseCase: RenewServerOrderUseCase,
    private val clock: Clock,
    configKrate: CachedKrate<PluginConfig>
) : Logger by JUtiltLogger("AstraOrders-RefreshServerOrdersUseCase").withoutParentHandlers() {
    private val config by configKrate

    suspend operator fun invoke() {
        val latestOrders = orderRepository.loadLatestServerOrders()
            .onFailure { t -> error(t) { "#invoke could not load server orders" } }
            .getOrNull()
            ?: return
        expireRemovedServerOrdersUseCase.invoke(latestOrders)
        val ordersById = latestOrders.associateBy { order ->
            order.customer.tryCast<OrderCustomer.Server>()?.key?.value
        }
        config.serverOrders.orders
            .filter { serverOrder -> ordersById[serverOrder.id].isRenewableAt(clock.now()) }
            .forEach { serverOrder -> renewServerOrderUseCase.invoke(serverOrder) }
    }
}
