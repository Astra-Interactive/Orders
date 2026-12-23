package ru.astrainteractive.astraorders.service.warmup

import ru.astrainteractive.astraorders.data.dao.order.api.DisputedOperationRepository
import ru.astrainteractive.klibs.mikro.core.logging.JUtiltLogger
import ru.astrainteractive.klibs.mikro.core.logging.Logger
import kotlin.time.Clock

internal class DisputedOperationWarmUp(
    private val disputedOperationRepository: DisputedOperationRepository,
    clock: Clock
) : Logger by JUtiltLogger("AstraOrders-DisputedOperationWarmUp").withoutParentHandlers() {
    private val startedAt = clock.now()

    suspend fun warmUp() {
        disputedOperationRepository.disputeUnfinished(startedAt)
            .onFailure { t -> error(t) { "#warmUp could not check unfinished operations" } }
            .getOrDefault(emptyList())
            .forEach { operation -> warn { "Unfinished operation, see /orders admin pending: $operation" } }
    }
}
