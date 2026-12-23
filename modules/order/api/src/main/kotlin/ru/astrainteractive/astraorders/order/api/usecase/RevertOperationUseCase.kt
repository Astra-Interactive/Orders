package ru.astrainteractive.astraorders.order.api.usecase

import ru.astrainteractive.astraorders.data.dao.order.api.OrderOperationRepository
import ru.astrainteractive.astraorders.data.dao.order.model.OperationOutcome
import ru.astrainteractive.astraorders.data.dao.order.model.OrderOperation
import kotlin.Result.Companion.success
import kotlin.time.Clock

internal class RevertOperationUseCase(
    private val orderOperationRepository: OrderOperationRepository,
    private val disputeOperationUseCase: DisputeOperationUseCase,
    private val clock: Clock
) {
    suspend operator fun invoke(operation: OrderOperation, isItemReturned: Boolean): Result<OperationOutcome> {
        return orderOperationRepository.revert(
            id = operation.id,
            isItemReturned = isItemReturned,
            finishedAt = clock.now()
        ).fold(
            onSuccess = ::success,
            onFailure = { t -> Result.failure(disputeOperationUseCase.invoke(operation, t)) }
        )
    }
}
