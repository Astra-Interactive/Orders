package ru.astrainteractive.astraorders.order.api.usecase

import ru.astrainteractive.astraorders.data.dao.order.model.OrderOperation
import ru.astrainteractive.astraorders.order.api.api.PlayerWallet
import ru.astrainteractive.astraorders.order.api.model.OrderRequestError

internal class PayDeliveryUseCase(
    private val playerWallet: PlayerWallet,
    private val revertOperationUseCase: RevertOperationUseCase,
    private val disputeOperationUseCase: DisputeOperationUseCase
) {
    suspend operator fun invoke(operation: OrderOperation): Result<Unit> {
        val isPaid = playerWallet.give(operation.player.uuid, operation.money).getOrElse { t ->
            if (t !is OrderRequestError.EconomyUnavailable) {
                return Result.failure(disputeOperationUseCase.invoke(operation, t))
            }
            false
        }
        if (isPaid) return Result.success(Unit)
        revertOperationUseCase.invoke(operation, isItemReturned = true)
            .onFailure { t -> return Result.failure(t) }
        return Result.failure(OrderRequestError.PayoutFailed())
    }
}
