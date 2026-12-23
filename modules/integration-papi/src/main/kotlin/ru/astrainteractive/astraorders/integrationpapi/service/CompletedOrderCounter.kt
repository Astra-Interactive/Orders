package ru.astrainteractive.astraorders.integrationpapi.service

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.conflate
import kotlinx.coroutines.flow.filterIsInstance
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.onStart
import ru.astrainteractive.astralibs.lifecycle.Lifecycle
import ru.astrainteractive.astraorders.data.dao.order.api.OrderRepository
import ru.astrainteractive.astraorders.integrationpapi.api.CompletedOrderCounts
import ru.astrainteractive.astraorders.order.api.api.OrderEventPublisher
import ru.astrainteractive.astraorders.order.api.model.OrderEvent
import ru.astrainteractive.klibs.mikro.core.logging.JUtiltLogger
import ru.astrainteractive.klibs.mikro.core.logging.Logger
import java.util.UUID

internal class CompletedOrderCounter(
    private val orderRepository: OrderRepository,
    private val orderEventPublisher: OrderEventPublisher,
    private val ioScope: CoroutineScope
) : CompletedOrderCounts,
    Lifecycle,
    Logger by JUtiltLogger("AstraOrders-CompletedOrderCounter").withoutParentHandlers() {
    private val counts = MutableStateFlow<Map<UUID, Int>>(emptyMap())
    private var job: Job? = null

    private suspend fun refresh() {
        orderRepository.loadCompletedOrderCounts()
            .onSuccess { loaded -> counts.value = loaded }
            .onFailure { t -> error(t) { "#refresh could not count completed orders" } }
    }

    override fun findCount(player: UUID): Int = counts.value[player] ?: 0

    override fun onEnable() {
        job = orderEventPublisher.events
            .filterIsInstance<OrderEvent.Completed>()
            .map { }
            .onStart { emit(Unit) }
            .conflate()
            .onEach { refresh() }
            .launchIn(ioScope)
    }

    override fun onDisable() {
        job?.cancel()
    }
}
