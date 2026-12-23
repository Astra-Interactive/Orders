package ru.astrainteractive.astraorders.order.api.usecase

import ru.astrainteractive.astraorders.data.dao.order.api.OrderOperationRepository
import ru.astrainteractive.astraorders.data.dao.order.model.OrderOperation
import ru.astrainteractive.astraorders.order.api.api.PlayerInventoryBridge
import ru.astrainteractive.astraorders.order.api.model.OrderRequestError

internal class TakeDeliveryItemsUseCase(
    private val orderOperationRepository: OrderOperationRepository,
    private val playerInventoryBridge: PlayerInventoryBridge,
    private val revertOperationUseCase: RevertOperationUseCase,
    private val disputeOperationUseCase: DisputeOperationUseCase
) {
    suspend operator fun invoke(operation: OrderOperation): Result<Unit> {
        val isTaken = playerInventoryBridge.takeItems(
            player = operation.player.uuid,
            item = operation.item,
            amount = operation.itemAmount
        ).getOrElse { t -> return Result.failure(disputeOperationUseCase.invoke(operation, t)) }
        if (!isTaken) {
            revertOperationUseCase.invoke(operation, isItemReturned = false)
                .onFailure { t -> return Result.failure(t) }
            return Result.failure(OrderRequestError.NotEnoughItems())
        }
        orderOperationRepository.markItemsTaken(operation.id)
            .onFailure { t -> return Result.failure(disputeOperationUseCase.invoke(operation, t)) }
        return Result.success(Unit)
    }
}
