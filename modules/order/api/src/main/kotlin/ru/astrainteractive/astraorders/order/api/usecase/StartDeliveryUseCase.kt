package ru.astrainteractive.astraorders.order.api.usecase

import ru.astrainteractive.astralibs.server.player.OnlineKPlayer
import ru.astrainteractive.astraorders.core.settings.model.PluginConfig
import ru.astrainteractive.astraorders.data.dao.order.api.OrderOperationRepository
import ru.astrainteractive.astraorders.data.dao.order.api.OrderRepository
import ru.astrainteractive.astraorders.data.dao.order.model.DeliveryRequest
import ru.astrainteractive.astraorders.data.dao.order.model.OrderId
import ru.astrainteractive.astraorders.data.dao.order.model.OrderOperation
import ru.astrainteractive.astraorders.data.dao.order.model.OrderStorageError
import ru.astrainteractive.astraorders.data.dao.order.util.toMoney
import ru.astrainteractive.astraorders.order.api.api.PlayerInventoryBridge
import ru.astrainteractive.astraorders.order.api.model.OrderRequestError
import ru.astrainteractive.astraorders.order.api.util.toOrderPlayer
import ru.astrainteractive.klibs.kstorage.api.CachedKrate
import ru.astrainteractive.klibs.kstorage.api.getValue
import kotlin.time.Clock

internal class StartDeliveryUseCase(
    private val orderRepository: OrderRepository,
    private val orderOperationRepository: OrderOperationRepository,
    private val playerInventoryBridge: PlayerInventoryBridge,
    private val clock: Clock,
    configKrate: CachedKrate<PluginConfig>
) {
    private val config by configKrate

    private fun createPayoutLimit(): DeliveryRequest.PayoutLimit {
        return DeliveryRequest.PayoutLimit(
            money = config.serverOrders.payoutLimit.toMoney(),
            since = clock.now() - config.serverOrders.payoutPeriod
        )
    }

    suspend operator fun invoke(
        performer: OnlineKPlayer,
        orderId: OrderId,
        wantedAmount: Int
    ): Result<OrderOperation> {
        val order = orderRepository.findOrder(orderId)
            .getOrElse { t -> return Result.failure(t) }
            ?: return Result.failure(OrderStorageError.OrderNotActive())
        val ownedAmount = playerInventoryBridge.countItems(performer.uuid, order.item)
        val amount = wantedAmount.coerceAtMost(ownedAmount)
        if (amount <= 0) return Result.failure(OrderRequestError.NotEnoughItems())
        val request = DeliveryRequest(
            orderId = order.id,
            performer = performer.toOrderPlayer(),
            amount = amount,
            requestedAt = clock.now(),
            serverPayoutLimit = createPayoutLimit()
        )
        return orderOperationRepository.startDelivery(request)
    }
}
