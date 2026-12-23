package ru.astrainteractive.astraorders.data.dao.order.api

import ru.astrainteractive.astraorders.data.dao.order.model.CollectionRequest
import ru.astrainteractive.astraorders.data.dao.order.model.DeliveryRequest
import ru.astrainteractive.astraorders.data.dao.order.model.OperationId
import ru.astrainteractive.astraorders.data.dao.order.model.OperationOutcome
import ru.astrainteractive.astraorders.data.dao.order.model.OrderOperation
import ru.astrainteractive.astraorders.data.dao.order.model.OrderPlacement
import ru.astrainteractive.astraorders.data.dao.order.model.RefundRequest
import kotlin.time.Instant

interface OrderOperationRepository {
    suspend fun startPlacement(placement: OrderPlacement): Result<OrderOperation>

    suspend fun startDelivery(request: DeliveryRequest): Result<OrderOperation>

    suspend fun startRefund(request: RefundRequest): Result<OrderOperation>

    suspend fun startCollection(request: CollectionRequest): Result<OrderOperation>

    suspend fun markItemsTaken(id: OperationId): Result<Unit>

    suspend fun finish(id: OperationId, finishedAt: Instant): Result<OperationOutcome>

    suspend fun finishCollection(
        id: OperationId,
        givenAmount: Int,
        finishedAt: Instant
    ): Result<OperationOutcome>

    suspend fun revert(
        id: OperationId,
        isItemReturned: Boolean,
        finishedAt: Instant
    ): Result<OperationOutcome>

    suspend fun dispute(id: OperationId): Result<Unit>
}
