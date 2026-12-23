package ru.astrainteractive.astraorders.order.api.api

import kotlinx.coroutines.flow.Flow
import ru.astrainteractive.astraorders.order.api.model.OrderEvent

interface OrderEventPublisher {
    val events: Flow<OrderEvent>

    suspend fun publish(events: List<OrderEvent>)
}
