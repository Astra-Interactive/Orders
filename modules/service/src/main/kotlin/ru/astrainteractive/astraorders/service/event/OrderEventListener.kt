package ru.astrainteractive.astraorders.service.event

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import ru.astrainteractive.astralibs.lifecycle.Lifecycle
import ru.astrainteractive.astraorders.order.api.api.OrderEventPublisher
import ru.astrainteractive.astraorders.order.api.model.OrderEvent
import ru.astrainteractive.astraorders.service.api.OrderDigestQueue

internal class OrderEventListener(
    private val orderEventPublisher: OrderEventPublisher,
    private val orderNoticeListener: OrderNoticeListener,
    private val orderCompletionListener: OrderCompletionListener,
    private val orderDigestQueue: OrderDigestQueue,
    private val ioScope: CoroutineScope
) : Lifecycle {
    private var job: Job? = null

    private suspend fun onEvent(event: OrderEvent) {
        orderNoticeListener.onEvent(event)
        orderCompletionListener.onEvent(event)
        if (event is OrderEvent.Placed) orderDigestQueue.enqueue(event.order)
    }

    override fun onEnable() {
        job = orderEventPublisher.events
            .onEach(::onEvent)
            .launchIn(ioScope)
    }

    override fun onDisable() {
        job?.cancel()
    }
}
