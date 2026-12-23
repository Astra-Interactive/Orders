package ru.astrainteractive.astraorders.order.api.usecase

import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.withContext
import ru.astrainteractive.astralibs.server.player.OnlineKPlayer
import ru.astrainteractive.astraorders.data.dao.order.model.OperationOutcome
import ru.astrainteractive.astraorders.data.dao.order.model.OrderId
import ru.astrainteractive.astraorders.data.dao.order.model.OrderOperation

class DeliverItemsUseCase internal constructor(
    private val startDeliveryUseCase: StartDeliveryUseCase,
    private val takeDeliveryItemsUseCase: TakeDeliveryItemsUseCase,
    private val payDeliveryUseCase: PayDeliveryUseCase,
    private val finishOperationUseCase: FinishOperationUseCase
) {
    suspend operator fun invoke(
        performer: OnlineKPlayer,
        orderId: OrderId,
        wantedAmount: Int
    ): Result<OrderOperation> {
        return withContext(NonCancellable) {
            val operation = startDeliveryUseCase.invoke(
                performer = performer,
                orderId = orderId,
                wantedAmount = wantedAmount
            ).getOrElse { t -> return@withContext Result.failure(t) }
            takeDeliveryItemsUseCase.invoke(operation)
                .onFailure { t -> return@withContext Result.failure(t) }
            payDeliveryUseCase.invoke(operation)
                .onFailure { t -> return@withContext Result.failure(t) }
            finishOperationUseCase.invoke(operation).map(OperationOutcome::operation)
        }
    }
}
