package ru.astrainteractive.astraorders.order.api.memory

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import ru.astrainteractive.astraorders.order.api.api.OrderEventPublisher
import ru.astrainteractive.astraorders.order.api.model.OrderEvent

internal class InMemoryOrderEventPublisher : OrderEventPublisher {
    private val mutableEvents = MutableSharedFlow<OrderEvent>(extraBufferCapacity = EVENT_BUFFER)

    override val events: Flow<OrderEvent> = mutableEvents.asSharedFlow()

    override suspend fun publish(events: List<OrderEvent>) {
        events.forEach { event -> mutableEvents.emit(event) }
    }

    companion object {
        private const val EVENT_BUFFER = 1024
    }
}
