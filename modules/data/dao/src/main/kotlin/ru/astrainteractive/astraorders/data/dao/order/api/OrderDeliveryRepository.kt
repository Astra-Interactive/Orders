package ru.astrainteractive.astraorders.data.dao.order.api

import ru.astrainteractive.astraorders.data.dao.order.model.DeliveryId
import ru.astrainteractive.astraorders.data.dao.order.model.OrderDelivery
import ru.astrainteractive.astraorders.data.dao.order.model.OrderId
import ru.astrainteractive.astraorders.data.dao.order.model.OrderPlayer
import java.util.UUID

interface OrderDeliveryRepository {
    suspend fun loadPerformers(orderId: OrderId): Result<List<OrderPlayer>>

    suspend fun loadUnseenDeliveries(customer: UUID): Result<List<OrderDelivery>>

    suspend fun markSeen(ids: List<DeliveryId>): Result<Unit>
}
