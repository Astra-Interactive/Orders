package ru.astrainteractive.astraorders.order.api.usecase

import ru.astrainteractive.astralibs.server.player.OnlineKPlayer
import ru.astrainteractive.astraorders.core.settings.model.PluginConfig
import ru.astrainteractive.astraorders.core.settings.model.PluginPermission
import ru.astrainteractive.astraorders.data.dao.order.api.OrderOperationRepository
import ru.astrainteractive.astraorders.data.dao.order.model.OrderOperation
import ru.astrainteractive.astraorders.data.dao.order.model.OrderPlacement
import ru.astrainteractive.astraorders.order.api.api.ItemCatalog
import ru.astrainteractive.astraorders.order.api.model.OrderDraft
import ru.astrainteractive.astraorders.order.api.model.OrderRequestError
import ru.astrainteractive.astraorders.order.api.util.computeCommission
import ru.astrainteractive.astraorders.order.api.util.findDraftError
import ru.astrainteractive.astraorders.order.api.util.toOrderPlayer
import ru.astrainteractive.klibs.kstorage.api.CachedKrate
import ru.astrainteractive.klibs.kstorage.api.getValue
import kotlin.time.Clock

internal class StartPlacementUseCase(
    private val orderOperationRepository: OrderOperationRepository,
    private val itemCatalog: ItemCatalog,
    private val clock: Clock,
    configKrate: CachedKrate<PluginConfig>
) {
    private val config by configKrate

    suspend operator fun invoke(customer: OnlineKPlayer, draft: OrderDraft): Result<OrderOperation> {
        val limits = config.order
        if (itemCatalog.findItem(draft.item) == null) return Result.failure(OrderRequestError.ItemNotAllowed())
        val draftError = limits.findDraftError(draft)
        if (draftError != null) return Result.failure(draftError)
        val now = clock.now()
        val permittedOrders = customer.maxPermissionSize(PluginPermission.CreateMax) ?: 0
        val placement = OrderPlacement(
            customer = customer.toOrderPlayer(),
            item = draft.item,
            amount = draft.amount,
            reward = draft.reward,
            commission = limits.computeCommission(draft.reward),
            createdAt = now,
            expiresAt = now + limits.duration,
            maxActiveOrders = permittedOrders.coerceAtLeast(limits.maxActiveOrders),
            cooldown = limits.placementCooldown
        )
        return orderOperationRepository.startPlacement(placement)
    }
}
