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
import ru.astrainteractive.astraorders.data.dao.order.model.CustomerDelivery
import ru.astrainteractive.astraorders.integrationpapi.api.CompletedOrderCounts
import ru.astrainteractive.astraorders.order.api.api.OrderEventPublisher
import ru.astrainteractive.astraorders.order.api.model.OrderEvent
import ru.astrainteractive.klibs.mikro.core.logging.JUtiltLogger
import ru.astrainteractive.klibs.mikro.core.logging.Logger
import java.util.UUID
import kotlin.time.Clock
import kotlin.time.Duration.Companion.days

internal class CompletedOrderCounter(
    private val orderRepository: OrderRepository,
    private val orderEventPublisher: OrderEventPublisher,
    private val ioScope: CoroutineScope,
    private val clock: Clock
) : CompletedOrderCounts,
    Lifecycle,
    Logger by JUtiltLogger("AstraOrders-CompletedOrderCounter") {
    private val counts = MutableStateFlow<Map<UUID, Int>>(emptyMap())
    private val customerDeliveries = MutableStateFlow<List<CustomerDelivery>>(emptyList())
    private var job: Job? = null

    override fun countCompleted(player: UUID): Int = counts.value[player] ?: 0

    override fun countWeekCustomers(player: UUID): Int {
        val since = clock.now() - 7.days
        return customerDeliveries.value.count { delivery ->
            delivery.performer == player && delivery.deliveredAt > since
        }
    }

    override fun onEnable() {
        job = orderEventPublisher.events
            .filterIsInstance<OrderEvent.Completed>()
            .map { }
            .onStart { emit(Unit) }
            .conflate()
            .onEach {
                orderRepository.loadCompletedOrderCounts()
                    .onSuccess { loaded -> counts.value = loaded }
                    .onFailure { t -> error(t) { "#onEnable could not count completed orders" } }
                orderRepository.loadLatestCustomerDeliveries(since = clock.now() - 7.days)
                    .onSuccess { loaded -> customerDeliveries.value = loaded }
                    .onFailure { t -> error(t) { "#onEnable could not load the customers of the week" } }
            }
            .launchIn(ioScope)
    }

    override fun onDisable() {
        job?.cancel()
    }
}
