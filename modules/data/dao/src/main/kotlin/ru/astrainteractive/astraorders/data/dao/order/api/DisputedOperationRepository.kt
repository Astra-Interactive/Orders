package ru.astrainteractive.astraorders.data.dao.order.api

import ru.astrainteractive.astraorders.data.dao.order.model.OperationId
import ru.astrainteractive.astraorders.data.dao.order.model.OrderOperation
import kotlin.time.Instant

interface DisputedOperationRepository {
    suspend fun loadDisputed(): Result<List<OrderOperation>>

    suspend fun disputeUnfinished(startedBefore: Instant): Result<List<OrderOperation>>

    suspend fun claim(id: OperationId): Result<OrderOperation>
}
