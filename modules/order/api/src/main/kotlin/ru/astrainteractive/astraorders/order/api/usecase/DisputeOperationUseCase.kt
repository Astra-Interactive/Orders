package ru.astrainteractive.astraorders.order.api.usecase

import ru.astrainteractive.astraorders.data.dao.order.api.OrderOperationRepository
import ru.astrainteractive.astraorders.data.dao.order.model.OrderOperation
import ru.astrainteractive.astraorders.order.api.model.OrderRequestError
import ru.astrainteractive.klibs.mikro.core.logging.JUtiltLogger
import ru.astrainteractive.klibs.mikro.core.logging.Logger

internal class DisputeOperationUseCase(
    private val orderOperationRepository: OrderOperationRepository
) : Logger by JUtiltLogger("AstraOrders-DisputeOperationUseCase").withoutParentHandlers() {
    suspend operator fun invoke(operation: OrderOperation, cause: Throwable?): OrderRequestError.OperationDisputed {
        val disputed = OrderRequestError.OperationDisputed(operation.id, cause)
        error(disputed) { "#invoke the operation was interrupted: $operation" }
        orderOperationRepository.dispute(operation.id)
            .onFailure { t -> error(t) { "#invoke could not mark operation ${operation.id.value}" } }
        return disputed
    }
}
