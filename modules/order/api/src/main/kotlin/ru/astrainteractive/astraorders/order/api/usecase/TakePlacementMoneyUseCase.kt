package ru.astrainteractive.astraorders.order.api.usecase

import ru.astrainteractive.astraorders.data.dao.order.model.OrderOperation
import ru.astrainteractive.astraorders.order.api.api.PlayerWallet
import ru.astrainteractive.astraorders.order.api.model.OrderRequestError

internal class TakePlacementMoneyUseCase(
    private val playerWallet: PlayerWallet,
    private val revertOperationUseCase: RevertOperationUseCase,
    private val disputeOperationUseCase: DisputeOperationUseCase
) {
    private suspend fun reject(operation: OrderOperation, refusal: OrderRequestError): Result<Unit> {
        revertOperationUseCase.invoke(operation, isItemReturned = false)
            .onFailure { t -> return Result.failure(t) }
        return Result.failure(refusal)
    }

    suspend operator fun invoke(operation: OrderOperation): Result<Unit> {
        val isTaken = playerWallet.take(operation.player.uuid, operation.money).getOrElse { t ->
            if (t is OrderRequestError.EconomyUnavailable) return reject(operation, t)
            return Result.failure(disputeOperationUseCase.invoke(operation, t))
        }
        if (!isTaken) return reject(operation, OrderRequestError.NotEnoughMoney(operation.money))
        return Result.success(Unit)
    }
}
