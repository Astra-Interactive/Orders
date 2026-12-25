package ru.astrainteractive.astraorders.order.api.usecase

import ru.astrainteractive.astraorders.data.dao.order.api.OrderOperationRepository
import ru.astrainteractive.astraorders.data.dao.order.model.OrderOperation
import ru.astrainteractive.astraorders.order.api.model.OrderRequestError
import ru.astrainteractive.klibs.mikro.core.logging.JUtiltLogger
import ru.astrainteractive.klibs.mikro.core.logging.Logger

internal class DisputeOperationUseCase(
    private val orderOperationRepository: OrderOperationRepository
) : Logger by JUtiltLogger("AstraOrders-DisputeOperationUseCase") {
    suspend operator fun invoke(operation: OrderOperation, t: Throwable?): OrderRequestError.OperationDisputed {
        val disputed = OrderRequestError.OperationDisputed(operation.id, t)
        error(disputed) { "#invoke the operation was interrupted: $operation" }
        orderOperationRepository.dispute(operation.id)
            .onFailure { cause -> error(cause) { "#invoke could not mark operation ${operation.id.value}" } }
        return disputed
    }
}
