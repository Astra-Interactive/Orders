package ru.astrainteractive.astraorders.order.api.usecase

import ru.astrainteractive.astraorders.data.dao.order.api.OrderOperationRepository
import ru.astrainteractive.astraorders.data.dao.order.model.OrderOperation
import ru.astrainteractive.astraorders.order.api.api.PlayerInventoryBridge
import kotlin.time.Clock

internal class GiveStoredItemsUseCase(
    private val orderOperationRepository: OrderOperationRepository,
    private val playerInventoryBridge: PlayerInventoryBridge,
    private val disputeOperationUseCase: DisputeOperationUseCase,
    private val clock: Clock
) {
    suspend operator fun invoke(operation: OrderOperation): Result<Int> {
        val givenAmount = playerInventoryBridge.giveItems(
            player = operation.player.uuid,
            item = operation.item,
            amount = operation.itemAmount
        ).getOrElse { t -> return Result.failure(disputeOperationUseCase.invoke(operation, t)) }
        orderOperationRepository.finishCollection(
            id = operation.id,
            givenAmount = givenAmount,
            finishedAt = clock.now()
        ).onFailure { t -> return Result.failure(disputeOperationUseCase.invoke(operation, t)) }
        return Result.success(givenAmount)
    }
}
