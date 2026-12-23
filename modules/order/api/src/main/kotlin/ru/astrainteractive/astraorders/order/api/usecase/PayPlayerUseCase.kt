package ru.astrainteractive.astraorders.order.api.usecase

import ru.astrainteractive.astraorders.data.dao.order.model.Money
import ru.astrainteractive.astraorders.data.dao.order.model.OrderOperation
import ru.astrainteractive.astraorders.order.api.api.PlayerWallet

internal class PayPlayerUseCase(
    private val playerWallet: PlayerWallet,
    private val disputeOperationUseCase: DisputeOperationUseCase
) {
    suspend operator fun invoke(operation: OrderOperation, money: Money): Result<Unit> {
        val isPaid = playerWallet.give(operation.player.uuid, money)
            .getOrElse { t -> return Result.failure(disputeOperationUseCase.invoke(operation, t)) }
        if (!isPaid) return Result.failure(disputeOperationUseCase.invoke(operation, null))
        return Result.success(Unit)
    }
}
