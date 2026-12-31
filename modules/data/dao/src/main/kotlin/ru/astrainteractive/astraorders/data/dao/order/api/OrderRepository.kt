package ru.astrainteractive.astraorders.data.dao.order.api

import ru.astrainteractive.astraorders.data.dao.order.model.CustomerDelivery
import ru.astrainteractive.astraorders.data.dao.order.model.Order
import ru.astrainteractive.astraorders.data.dao.order.model.OrderId
import ru.astrainteractive.astraorders.data.dao.order.model.OrderPage
import ru.astrainteractive.astraorders.data.dao.order.model.OrderPageRequest
import ru.astrainteractive.astraorders.data.dao.order.model.OrderPlayer
import ru.astrainteractive.astraorders.data.dao.order.model.ServerOrderPlacement
import java.util.UUID
import kotlin.time.Instant

interface OrderRepository {
    suspend fun loadOrder(id: OrderId): Result<Order?>

    suspend fun loadOrderPage(request: OrderPageRequest): Result<OrderPage>

    suspend fun loadCustomer(name: String): Result<OrderPlayer?>

    suspend fun loadOverdueOrders(now: Instant): Result<List<Order>>

    suspend fun loadLatestServerOrders(): Result<List<Order>>

    suspend fun addServerOrder(placement: ServerOrderPlacement): Result<Order>

    suspend fun expireServerOrder(id: OrderId): Result<Order>

    suspend fun loadCompletedOrderCounts(): Result<Map<UUID, Int>>

    suspend fun loadLatestCustomerDeliveries(since: Instant): Result<List<CustomerDelivery>>
}
