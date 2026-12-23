package ru.astrainteractive.astraorders.order.api.usecase

import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.withContext
import ru.astrainteractive.astraorders.data.dao.order.api.OrderOperationRepository
import ru.astrainteractive.astraorders.data.dao.order.model.Money
import ru.astrainteractive.astraorders.data.dao.order.model.Order
import ru.astrainteractive.astraorders.data.dao.order.model.OrderStatus
import ru.astrainteractive.astraorders.data.dao.order.model.RefundRequest
import kotlin.time.Clock

internal class RefundOrderUseCase(
    private val orderOperationRepository: OrderOperationRepository,
    private val payPlayerUseCase: PayPlayerUseCase,
    private val finishOperationUseCase: FinishOperationUseCase,
    private val clock: Clock
) {
    suspend operator fun invoke(order: Order, closedStatus: OrderStatus): Result<Money> {
        val request = RefundRequest(
            orderId = order.id,
            closedStatus = closedStatus,
            requestedAt = clock.now()
        )
        return withContext(NonCancellable) {
            val operation = orderOperationRepository.startRefund(request)
                .getOrElse { t -> return@withContext Result.failure(t) }
            payPlayerUseCase.invoke(operation, operation.money)
                .onFailure { t -> return@withContext Result.failure(t) }
            finishOperationUseCase.invoke(operation).map { outcome -> outcome.operation.money }
        }
    }
}
