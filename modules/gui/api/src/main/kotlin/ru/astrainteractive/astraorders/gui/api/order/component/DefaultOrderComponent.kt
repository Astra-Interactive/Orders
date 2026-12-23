package ru.astrainteractive.astraorders.gui.api.order.component

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import ru.astrainteractive.astralibs.coroutines.withTimings
import ru.astrainteractive.astralibs.server.player.OnlineKPlayer
import ru.astrainteractive.astraorders.data.dao.order.api.OrderRepository
import ru.astrainteractive.astraorders.data.dao.order.model.OrderId
import ru.astrainteractive.astraorders.data.dao.order.util.isOwnedBy
import ru.astrainteractive.astraorders.gui.api.action.component.PlayerActionComponent
import ru.astrainteractive.astraorders.order.api.api.OrderEventPublisher
import ru.astrainteractive.astraorders.order.api.api.PlayerInventoryBridge
import ru.astrainteractive.klibs.mikro.core.coroutines.CoroutineFeature
import ru.astrainteractive.klibs.mikro.core.logging.JUtiltLogger
import ru.astrainteractive.klibs.mikro.core.logging.Logger

internal class DefaultOrderComponent(
    private val player: OnlineKPlayer,
    private val orderId: OrderId,
    private val orderRepository: OrderRepository,
    private val playerInventoryBridge: PlayerInventoryBridge,
    private val playerActionComponent: PlayerActionComponent,
    orderEventPublisher: OrderEventPublisher
) : OrderComponent,
    CoroutineFeature by CoroutineFeature.IO.withTimings(),
    Logger by JUtiltLogger("AstraOrders-OrderComponent").withoutParentHandlers() {
    private val mutex = Mutex()

    override val model = MutableStateFlow<OrderComponent.Model?>(null)

    private suspend fun load() {
        val order = orderRepository.findOrder(orderId)
            .onFailure { t -> error(t) { "#load could not load order ${orderId.value}" } }
            .getOrNull()
            ?: return
        model.value = OrderComponent.Model(
            order = order,
            ownedAmount = playerInventoryBridge.countItems(player.uuid, order.item),
            isOwner = order.isOwnedBy(player.uuid)
        )
    }

    override fun onDelivered(amount: Int) {
        if (mutex.isLocked) return
        launch {
            mutex.withLock {
                playerActionComponent.deliver(
                    player = player,
                    orderId = orderId,
                    amount = amount
                )
                load()
            }
        }
    }

    init {
        launch { load() }
        orderEventPublisher.events
            .filter { event -> event.order.id == orderId }
            .onEach { load() }
            .launchIn(this)
    }
}
