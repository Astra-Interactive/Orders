package ru.astrainteractive.astraorders.service.event

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancelChildren
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.job
import ru.astrainteractive.astralibs.lifecycle.Lifecycle
import ru.astrainteractive.astraorders.order.api.api.OrderEventPublisher
import ru.astrainteractive.astraorders.order.api.model.OrderEvent
import ru.astrainteractive.astraorders.service.api.OrderDigestQueue

internal class OrderEventListener(
    private val orderEventPublisher: OrderEventPublisher,
    private val orderNoticeListener: OrderNoticeListener,
    private val orderCompletionListener: OrderCompletionListener,
    private val orderDigestQueue: OrderDigestQueue,
    ioScope: CoroutineScope
) : Lifecycle {
    private val listenerScope: CoroutineScope = ioScope.coroutineContext.job
        .let(::SupervisorJob)
        .let(ioScope.coroutineContext::plus)
        .let(::CoroutineScope)

    private suspend fun onEvent(event: OrderEvent) {
        orderNoticeListener.onEvent(event)
        orderCompletionListener.onEvent(event)
        if (event is OrderEvent.Placed) orderDigestQueue.enqueue(event.order)
    }

    override fun onEnable() {
        listenerScope.coroutineContext.cancelChildren()
        orderEventPublisher.events
            .onEach(::onEvent)
            .launchIn(listenerScope)
    }

    override fun onDisable() {
        listenerScope.coroutineContext.cancelChildren()
    }
}
