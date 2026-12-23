package ru.astrainteractive.astraorders.order.api.usecase

import ru.astrainteractive.astraorders.data.dao.order.api.OrderOperationRepository
import ru.astrainteractive.astraorders.data.dao.order.model.OperationOutcome
import ru.astrainteractive.astraorders.data.dao.order.model.OrderOperation
import ru.astrainteractive.astraorders.order.api.api.OrderEventPublisher
import ru.astrainteractive.astraorders.order.api.util.toEvents
import kotlin.time.Clock

internal class FinishOperationUseCase(
    private val orderOperationRepository: OrderOperationRepository,
    private val disputeOperationUseCase: DisputeOperationUseCase,
    private val orderEventPublisher: OrderEventPublisher,
    private val clock: Clock
) {
    suspend operator fun invoke(operation: OrderOperation): Result<OperationOutcome> {
        val outcome = orderOperationRepository.finish(operation.id, clock.now())
            .getOrElse { t -> return Result.failure(disputeOperationUseCase.invoke(operation, t)) }
        orderEventPublisher.publish(outcome.toEvents())
        return Result.success(outcome)
    }
}
