package ru.astrainteractive.astraorders.data.exposed.order

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import org.jetbrains.exposed.v1.core.ResultRow
import org.jetbrains.exposed.v1.core.eq
import org.jetbrains.exposed.v1.core.inList
import org.jetbrains.exposed.v1.jdbc.Database
import org.jetbrains.exposed.v1.jdbc.JdbcTransaction
import org.jetbrains.exposed.v1.jdbc.andWhere
import org.jetbrains.exposed.v1.jdbc.selectAll
import org.jetbrains.exposed.v1.jdbc.transactions.transaction
import org.jetbrains.exposed.v1.jdbc.update
import ru.astrainteractive.astraorders.data.dao.order.api.OrderDeliveryRepository
import ru.astrainteractive.astraorders.data.dao.order.model.DeliveryId
import ru.astrainteractive.astraorders.data.dao.order.model.OrderDelivery
import ru.astrainteractive.astraorders.data.dao.order.model.OrderId
import ru.astrainteractive.astraorders.data.dao.order.model.OrderPlayer
import ru.astrainteractive.astraorders.data.dao.order.model.OrderStorageError
import ru.astrainteractive.astraorders.data.exposed.order.table.DeliveryTable
import ru.astrainteractive.astraorders.data.exposed.order.util.toDelivery
import ru.astrainteractive.klibs.mikro.core.dispatchers.KotlinDispatchers
import ru.astrainteractive.klibs.mikro.core.logging.JUtiltLogger
import ru.astrainteractive.klibs.mikro.core.logging.Logger
import java.util.UUID

internal class ExposedOrderDeliveryRepository(
    private val databaseFlow: Flow<Database>,
    private val dispatchers: KotlinDispatchers,
    private val mutex: Mutex
) : OrderDeliveryRepository,
    Logger by JUtiltLogger("AstraOrders-ExposedOrderDeliveryRepository").withoutParentHandlers() {
    private suspend fun <T> query(tag: String, statement: JdbcTransaction.() -> T): Result<T> {
        return try {
            val value = mutex.withLock {
                withContext(dispatchers.IO) {
                    transaction(databaseFlow.first()) { statement.invoke(this) }
                }
            }
            Result.success(value)
        } catch (cancellation: CancellationException) {
            throw cancellation
        } catch (throwable: Throwable) {
            error(throwable) { "$tag: Error during execution" }
            Result.failure(OrderStorageError.QueryFailed(throwable))
        }
    }

    override suspend fun loadPerformers(orderId: OrderId): Result<List<OrderPlayer>> {
        return query("loadPerformers") {
            DeliveryTable.selectAll()
                .where { DeliveryTable.orderId eq orderId.value }
                .map { row -> row.toDelivery().performer }
                .distinctBy(OrderPlayer::uuid)
        }
    }

    override suspend fun loadUnseenDeliveries(customer: UUID): Result<List<OrderDelivery>> {
        return query("loadUnseenDeliveries") {
            DeliveryTable.selectAll()
                .where { DeliveryTable.customerUuid eq customer.toString() }
                .andWhere { DeliveryTable.isSeen eq false }
                .orderBy(DeliveryTable.id)
                .map(ResultRow::toDelivery)
        }
    }

    override suspend fun markSeen(ids: List<DeliveryId>): Result<Unit> {
        return query("markSeen") {
            DeliveryTable.update(
                where = { DeliveryTable.id inList ids.map(DeliveryId::value) },
                body = { statement -> statement[DeliveryTable.isSeen] = true }
            )
        }
    }
}
