package ru.astrainteractive.astraorders.order.api.usecase

import ru.astrainteractive.astraorders.core.settings.model.PluginConfig
import ru.astrainteractive.astraorders.data.dao.order.api.OrderRepository
import ru.astrainteractive.astraorders.data.dao.order.model.ItemKey
import ru.astrainteractive.astraorders.order.api.api.ItemCatalog
import ru.astrainteractive.astraorders.order.api.api.OrderEventPublisher
import ru.astrainteractive.astraorders.order.api.model.OrderEvent
import ru.astrainteractive.astraorders.order.api.util.toPlacement
import ru.astrainteractive.klibs.mikro.core.logging.JUtiltLogger
import ru.astrainteractive.klibs.mikro.core.logging.Logger
import kotlin.time.Clock

internal class RenewServerOrderUseCase(
    private val orderRepository: OrderRepository,
    private val itemCatalog: ItemCatalog,
    private val orderEventPublisher: OrderEventPublisher,
    private val clock: Clock
) : Logger by JUtiltLogger("AstraOrders-RenewServerOrderUseCase").withoutParentHandlers() {
    suspend operator fun invoke(serverOrder: PluginConfig.ServerOrder) {
        if (itemCatalog.findItem(ItemKey(serverOrder.item)) == null) {
            warn { "#invoke server order ${serverOrder.id} needs an unknown item ${serverOrder.item}" }
            return
        }
        orderRepository.addServerOrder(serverOrder.toPlacement(clock.now()))
            .onSuccess { order -> orderEventPublisher.publish(listOf(OrderEvent.Placed(order))) }
            .onFailure { t -> error(t) { "#invoke could not open server order ${serverOrder.id}" } }
    }
}
