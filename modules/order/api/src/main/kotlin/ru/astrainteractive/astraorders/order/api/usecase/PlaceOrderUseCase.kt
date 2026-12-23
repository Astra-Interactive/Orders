package ru.astrainteractive.astraorders.order.api.usecase

import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.withContext
import ru.astrainteractive.astralibs.server.player.OnlineKPlayer
import ru.astrainteractive.astraorders.data.dao.order.model.Order
import ru.astrainteractive.astraorders.data.dao.order.model.OrderStorageError
import ru.astrainteractive.astraorders.order.api.model.OrderDraft

class PlaceOrderUseCase internal constructor(
    private val startPlacementUseCase: StartPlacementUseCase,
    private val takePlacementMoneyUseCase: TakePlacementMoneyUseCase,
    private val finishOperationUseCase: FinishOperationUseCase
) {
    suspend operator fun invoke(customer: OnlineKPlayer, draft: OrderDraft): Result<Order> {
        return withContext(NonCancellable) {
            val operation = startPlacementUseCase.invoke(customer, draft)
                .getOrElse { t -> return@withContext Result.failure(t) }
            takePlacementMoneyUseCase.invoke(operation)
                .onFailure { t -> return@withContext Result.failure(t) }
            val order = finishOperationUseCase.invoke(operation)
                .getOrElse { t -> return@withContext Result.failure(t) }
                .order
                ?: return@withContext Result.failure(OrderStorageError.OrderNotActive())
            Result.success(order)
        }
    }
}
