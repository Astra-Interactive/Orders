package ru.astrainteractive.astraorders.service.service

import ru.astrainteractive.astralibs.service.ServiceTask
import ru.astrainteractive.astraorders.data.dao.order.api.OrderRepository
import ru.astrainteractive.astraorders.data.dao.order.model.Order
import ru.astrainteractive.astraorders.data.dao.order.model.OrderStatus
import ru.astrainteractive.astraorders.data.dao.order.model.OrderStorageError
import ru.astrainteractive.astraorders.order.api.usecase.CloseOrderUseCase
import ru.astrainteractive.astraorders.order.api.usecase.RefreshServerOrdersUseCase
import ru.astrainteractive.klibs.mikro.core.logging.JUtiltLogger
import ru.astrainteractive.klibs.mikro.core.logging.Logger
import kotlin.time.Clock

internal class OrderExpiryTask(
    private val orderRepository: OrderRepository,
    private val closeOrderUseCase: CloseOrderUseCase,
    private val refreshServerOrdersUseCase: RefreshServerOrdersUseCase,
    private val clock: Clock
) : ServiceTask, Logger by JUtiltLogger("AstraOrders-OrderExpiryTask").withoutParentHandlers() {
    private suspend fun expire(order: Order) {
        closeOrderUseCase.invoke(
            orderId = order.id,
            closedStatus = OrderStatus.EXPIRED,
            requester = null
        ).onFailure { t ->
            if (t is OrderStorageError.OrderBusy) return
            error(t) { "#expire could not close order ${order.id.value}" }
        }
    }

    override suspend fun execute() {
        orderRepository.loadOverdueOrders(clock.now())
            .onFailure { t -> error(t) { "#execute could not load overdue orders" } }
            .getOrDefault(emptyList())
            .forEach { order -> expire(order) }
        refreshServerOrdersUseCase.invoke()
    }
}
