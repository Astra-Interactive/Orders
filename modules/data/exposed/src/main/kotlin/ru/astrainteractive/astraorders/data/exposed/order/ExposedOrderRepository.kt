package ru.astrainteractive.astraorders.data.exposed.order

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import org.jetbrains.exposed.v1.core.LikePattern
import org.jetbrains.exposed.v1.core.ResultRow
import org.jetbrains.exposed.v1.core.SortOrder
import org.jetbrains.exposed.v1.core.countDistinct
import org.jetbrains.exposed.v1.core.eq
import org.jetbrains.exposed.v1.core.greater
import org.jetbrains.exposed.v1.core.inList
import org.jetbrains.exposed.v1.core.isNotNull
import org.jetbrains.exposed.v1.core.less
import org.jetbrains.exposed.v1.core.lessEq
import org.jetbrains.exposed.v1.core.like
import org.jetbrains.exposed.v1.core.lowerCase
import org.jetbrains.exposed.v1.core.max
import org.jetbrains.exposed.v1.core.or
import org.jetbrains.exposed.v1.jdbc.Database
import org.jetbrains.exposed.v1.jdbc.JdbcTransaction
import org.jetbrains.exposed.v1.jdbc.andWhere
import org.jetbrains.exposed.v1.jdbc.insertAndGetId
import org.jetbrains.exposed.v1.jdbc.select
import org.jetbrains.exposed.v1.jdbc.selectAll
import org.jetbrains.exposed.v1.jdbc.transactions.transaction
import org.jetbrains.exposed.v1.jdbc.update
import ru.astrainteractive.astraorders.data.dao.order.api.OrderRepository
import ru.astrainteractive.astraorders.data.dao.order.model.CustomerDelivery
import ru.astrainteractive.astraorders.data.dao.order.model.ItemKey
import ru.astrainteractive.astraorders.data.dao.order.model.Order
import ru.astrainteractive.astraorders.data.dao.order.model.OrderId
import ru.astrainteractive.astraorders.data.dao.order.model.OrderPage
import ru.astrainteractive.astraorders.data.dao.order.model.OrderPageRequest
import ru.astrainteractive.astraorders.data.dao.order.model.OrderPlayer
import ru.astrainteractive.astraorders.data.dao.order.model.OrderStatus
import ru.astrainteractive.astraorders.data.dao.order.model.OrderStorageError
import ru.astrainteractive.astraorders.data.dao.order.model.ServerOrderPlacement
import ru.astrainteractive.astraorders.data.dao.order.util.isBusy
import ru.astrainteractive.astraorders.data.exposed.order.table.DeliveryTable
import ru.astrainteractive.astraorders.data.exposed.order.table.OrderTable
import ru.astrainteractive.astraorders.data.exposed.order.util.toOrder
import ru.astrainteractive.klibs.mikro.core.dispatchers.KotlinDispatchers
import ru.astrainteractive.klibs.mikro.core.logging.JUtiltLogger
import ru.astrainteractive.klibs.mikro.core.logging.Logger
import java.util.UUID
import kotlin.time.Instant

internal class ExposedOrderRepository(
    private val databaseFlow: Flow<Database>,
    private val dispatchers: KotlinDispatchers,
    private val mutex: Mutex
) : OrderRepository,
    Logger by JUtiltLogger("AstraOrders-ExposedOrderRepository") {
    private suspend fun <T> query(tag: String, statement: JdbcTransaction.() -> T): Result<T> {
        return try {
            val value = mutex.withLock {
                withContext(dispatchers.IO) {
                    transaction(databaseFlow.first()) { statement.invoke(this) }
                }
            }
            Result.success(value)
        } catch (t: CancellationException) {
            throw t
        } catch (t: OrderStorageError) {
            Result.failure(t)
        } catch (t: Throwable) {
            error(t) { "$tag: Error during execution" }
            Result.failure(OrderStorageError.QueryFailed(t))
        }
    }

    override suspend fun loadOrder(id: OrderId): Result<Order?> {
        return query("loadOrder") {
            OrderTable.selectAll()
                .where { OrderTable.id eq id.value }
                .firstOrNull()
                ?.toOrder()
        }
    }

    override suspend fun loadOrderPage(request: OrderPageRequest): Result<OrderPage> {
        return query("loadOrderPage") {
            val ordersQuery = OrderTable.selectAll()
                .where { OrderTable.status eq OrderStatus.ACTIVE }
                .andWhere { OrderTable.expiresAt greater request.activeAt.toEpochMilliseconds() }
            if (request.isFullHidden) {
                ordersQuery.andWhere { OrderTable.acceptedAmount less OrderTable.amount }
            }
            request.customer?.let { customer ->
                ordersQuery.andWhere { OrderTable.customerUuid eq customer.toString() }
            }
            request.items?.let { items ->
                ordersQuery.andWhere { OrderTable.item inList items.map(ItemKey::value) }
            }
            request.search?.let { search ->
                val anyText = LikePattern("%", LIKE_ESCAPE)
                val customerName = LikePattern.ofLiteral(search.customerName.lowercase(), LIKE_ESCAPE)
                val namePattern = anyText + customerName + anyText
                ordersQuery.andWhere {
                    (OrderTable.customerName.lowerCase() like namePattern)
                        .or(OrderTable.item inList search.items.map(ItemKey::value))
                }
            }
            val totalAmount = ordersQuery.count().toInt()
            val sortColumn = when (request.sort.field) {
                OrderPageRequest.Sort.Field.CREATED_AT -> OrderTable.createdAt
                OrderPageRequest.Sort.Field.EXPIRES_AT -> OrderTable.expiresAt
                OrderPageRequest.Sort.Field.REWARD -> OrderTable.rewardCents
                OrderPageRequest.Sort.Field.PRICE_PER_ITEM -> OrderTable.pricePerItemMicros
                OrderPageRequest.Sort.Field.DELIVERED -> OrderTable.deliveredAmount
            }
            val sortOrder = if (request.sort.isAscending) SortOrder.ASC else SortOrder.DESC
            val orders = ordersQuery
                .orderBy(sortColumn, sortOrder)
                .orderBy(OrderTable.id, SortOrder.DESC)
                .limit(request.pageSize)
                .offset(request.page.toLong() * request.pageSize)
                .map(ResultRow::toOrder)
            OrderPage(orders, totalAmount)
        }
    }

    override suspend fun loadCustomer(name: String): Result<OrderPlayer?> {
        return query("loadCustomer") {
            OrderTable.select(OrderTable.customerUuid, OrderTable.customerName)
                .where { OrderTable.customerName.lowerCase() eq name.lowercase() }
                .andWhere { OrderTable.customerUuid.isNotNull() }
                .orderBy(OrderTable.id, SortOrder.DESC)
                .limit(1)
                .firstOrNull()
                ?.let { row ->
                    OrderPlayer(
                        uuid = UUID.fromString(row[OrderTable.customerUuid]),
                        name = row[OrderTable.customerName].orEmpty()
                    )
                }
        }
    }

    override suspend fun loadOverdueOrders(now: Instant): Result<List<Order>> {
        return query("loadOverdueOrders") {
            OrderTable.selectAll()
                .where { OrderTable.status eq OrderStatus.ACTIVE }
                .andWhere { OrderTable.expiresAt lessEq now.toEpochMilliseconds() }
                .map(ResultRow::toOrder)
        }
    }

    override suspend fun loadLatestServerOrders(): Result<List<Order>> {
        return query("loadLatestServerOrders") {
            val latestId = OrderTable.id.max()
            val latestIds = OrderTable.select(latestId)
                .where { OrderTable.serverKey.isNotNull() }
                .groupBy(OrderTable.serverKey)
                .mapNotNull { row -> row[latestId]?.value }
            OrderTable.selectAll()
                .where { OrderTable.id inList latestIds }
                .map(ResultRow::toOrder)
        }
    }

    override suspend fun addServerOrder(placement: ServerOrderPlacement): Result<Order> {
        return query("addServerOrder") {
            val orderId = OrderTable.insertAndGetId { statement ->
                statement[OrderTable.serverKey] = placement.key.value
                statement[OrderTable.item] = placement.item.value
                statement[OrderTable.amount] = placement.amount
                statement[OrderTable.rewardCents] = placement.reward.cents
                statement[OrderTable.pricePerItemMicros] = placement.reward.cents * MICROS_IN_CENT / placement.amount
                statement[OrderTable.status] = OrderStatus.ACTIVE
                statement[OrderTable.createdAt] = placement.createdAt.toEpochMilliseconds()
                statement[OrderTable.expiresAt] = placement.expiresAt.toEpochMilliseconds()
            }
            OrderTable.selectAll()
                .where { OrderTable.id eq orderId }
                .first()
                .toOrder()
        }
    }

    override suspend fun expireServerOrder(id: OrderId): Result<Order> {
        return query("expireServerOrder") {
            val order = OrderTable.selectAll()
                .where { OrderTable.id eq id.value }
                .andWhere { OrderTable.serverKey.isNotNull() }
                .andWhere { OrderTable.status eq OrderStatus.ACTIVE }
                .firstOrNull()
                ?.toOrder()
                ?: throw OrderStorageError.OrderNotActive()
            if (order.isBusy()) throw OrderStorageError.OrderBusy()
            OrderTable.update(
                where = { OrderTable.id eq id.value },
                body = { statement -> statement[OrderTable.status] = OrderStatus.EXPIRED }
            )
            order.copy(status = OrderStatus.EXPIRED)
        }
    }

    override suspend fun loadCompletedOrderCounts(): Result<Map<UUID, Int>> {
        return query("loadCompletedOrderCounts") {
            val completedAmount = DeliveryTable.orderId.countDistinct()
            DeliveryTable.innerJoin(OrderTable)
                .select(DeliveryTable.performerUuid, completedAmount)
                .where { OrderTable.status eq OrderStatus.COMPLETED }
                .groupBy(DeliveryTable.performerUuid)
                .associateBy(
                    keySelector = { row -> UUID.fromString(row[DeliveryTable.performerUuid]) },
                    valueTransform = { row -> row[completedAmount].toInt() }
                )
        }
    }

    override suspend fun loadLatestCustomerDeliveries(since: Instant): Result<List<CustomerDelivery>> {
        return query("loadLatestCustomerDeliveries") {
            val latestDeliveredAt = DeliveryTable.deliveredAt.max()
            DeliveryTable.innerJoin(OrderTable)
                .select(
                    DeliveryTable.performerUuid,
                    DeliveryTable.customerUuid,
                    latestDeliveredAt
                )
                .where { OrderTable.status eq OrderStatus.COMPLETED }
                .andWhere { DeliveryTable.customerUuid.isNotNull() }
                .andWhere { DeliveryTable.deliveredAt greater since.toEpochMilliseconds() }
                .groupBy(DeliveryTable.performerUuid, DeliveryTable.customerUuid)
                .mapNotNull { row ->
                    CustomerDelivery(
                        performer = UUID.fromString(row[DeliveryTable.performerUuid]),
                        customer = row[DeliveryTable.customerUuid]
                            ?.let(UUID::fromString)
                            ?: return@mapNotNull null,
                        deliveredAt = row[latestDeliveredAt]
                            ?.let(Instant::fromEpochMilliseconds)
                            ?: return@mapNotNull null
                    )
                }
        }
    }

    companion object {
        private const val LIKE_ESCAPE = '|'
        private const val MICROS_IN_CENT = 10_000L
    }
}
