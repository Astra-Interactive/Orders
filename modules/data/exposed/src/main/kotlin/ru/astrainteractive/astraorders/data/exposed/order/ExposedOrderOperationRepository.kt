package ru.astrainteractive.astraorders.data.exposed.order

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import org.jetbrains.exposed.v1.core.and
import org.jetbrains.exposed.v1.core.eq
import org.jetbrains.exposed.v1.core.greaterEq
import org.jetbrains.exposed.v1.core.inList
import org.jetbrains.exposed.v1.core.isNotNull
import org.jetbrains.exposed.v1.core.max
import org.jetbrains.exposed.v1.core.minus
import org.jetbrains.exposed.v1.core.neq
import org.jetbrains.exposed.v1.core.plus
import org.jetbrains.exposed.v1.core.sum
import org.jetbrains.exposed.v1.jdbc.Database
import org.jetbrains.exposed.v1.jdbc.JdbcTransaction
import org.jetbrains.exposed.v1.jdbc.andWhere
import org.jetbrains.exposed.v1.jdbc.deleteWhere
import org.jetbrains.exposed.v1.jdbc.insert
import org.jetbrains.exposed.v1.jdbc.insertAndGetId
import org.jetbrains.exposed.v1.jdbc.select
import org.jetbrains.exposed.v1.jdbc.selectAll
import org.jetbrains.exposed.v1.jdbc.transactions.transaction
import org.jetbrains.exposed.v1.jdbc.update
import ru.astrainteractive.astraorders.data.dao.order.api.OrderOperationRepository
import ru.astrainteractive.astraorders.data.dao.order.model.CollectionRequest
import ru.astrainteractive.astraorders.data.dao.order.model.DeliveryRequest
import ru.astrainteractive.astraorders.data.dao.order.model.Money
import ru.astrainteractive.astraorders.data.dao.order.model.OperationId
import ru.astrainteractive.astraorders.data.dao.order.model.OperationOutcome
import ru.astrainteractive.astraorders.data.dao.order.model.OrderCustomer
import ru.astrainteractive.astraorders.data.dao.order.model.OrderOperation
import ru.astrainteractive.astraorders.data.dao.order.model.OrderPlacement
import ru.astrainteractive.astraorders.data.dao.order.model.OrderStatus
import ru.astrainteractive.astraorders.data.dao.order.model.OrderStorageError
import ru.astrainteractive.astraorders.data.dao.order.model.RefundRequest
import ru.astrainteractive.astraorders.data.dao.order.util.acceptDelivery
import ru.astrainteractive.astraorders.data.dao.order.util.computeAffordableAmount
import ru.astrainteractive.astraorders.data.dao.order.util.computePayout
import ru.astrainteractive.astraorders.data.dao.order.util.computeRefund
import ru.astrainteractive.astraorders.data.dao.order.util.findDeliveryRefusal
import ru.astrainteractive.astraorders.data.dao.order.util.finish
import ru.astrainteractive.astraorders.data.dao.order.util.isBusy
import ru.astrainteractive.astraorders.data.dao.order.util.revert
import ru.astrainteractive.astraorders.data.exposed.order.table.DeliveryTable
import ru.astrainteractive.astraorders.data.exposed.order.table.OperationTable
import ru.astrainteractive.astraorders.data.exposed.order.table.OrderTable
import ru.astrainteractive.astraorders.data.exposed.order.table.StoredItemTable
import ru.astrainteractive.astraorders.data.exposed.order.util.toOperation
import ru.astrainteractive.astraorders.data.exposed.order.util.toOrder
import ru.astrainteractive.klibs.mikro.core.dispatchers.KotlinDispatchers
import ru.astrainteractive.klibs.mikro.core.logging.JUtiltLogger
import ru.astrainteractive.klibs.mikro.core.logging.Logger
import ru.astrainteractive.klibs.mikro.core.util.tryCast
import kotlin.time.Instant

internal class ExposedOrderOperationRepository(
    private val databaseFlow: Flow<Database>,
    private val dispatchers: KotlinDispatchers,
    private val mutex: Mutex
) : OrderOperationRepository,
    Logger by JUtiltLogger("AstraOrders-ExposedOrderOperationRepository") {
    private val unfinishedStages = listOf(OrderOperation.Stage.STARTED, OrderOperation.Stage.ITEMS_TAKEN)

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

    override suspend fun startPlacement(placement: OrderPlacement): Result<OrderOperation> {
        return query("startPlacement") {
            val activeOrders = OrderTable.selectAll()
                .where { OrderTable.customerUuid eq placement.customer.uuid.toString() }
                .andWhere { OrderTable.status inList listOf(OrderStatus.OPENING, OrderStatus.ACTIVE) }
                .count()
            if (activeOrders >= placement.maxActiveOrders) {
                throw OrderStorageError.TooManyOrders(placement.maxActiveOrders)
            }
            val lastCreatedAt = OrderTable.createdAt.max()
            val lastOrderCreatedAt = OrderTable.select(lastCreatedAt)
                .where { OrderTable.customerUuid eq placement.customer.uuid.toString() }
                .andWhere { OrderTable.status neq OrderStatus.REJECTED }
                .firstOrNull()
                ?.get(lastCreatedAt)
                ?.let(Instant::fromEpochMilliseconds)
            val cooldownEnd = lastOrderCreatedAt?.plus(placement.cooldown)
            if (cooldownEnd != null && cooldownEnd > placement.createdAt) {
                throw OrderStorageError.CooldownActive(cooldownEnd - placement.createdAt)
            }
            val orderId = OrderTable.insertAndGetId { statement ->
                statement[OrderTable.customerUuid] = placement.customer.uuid.toString()
                statement[OrderTable.customerName] = placement.customer.name
                statement[OrderTable.item] = placement.item.value
                statement[OrderTable.amount] = placement.amount
                statement[OrderTable.rewardCents] = placement.reward.cents
                statement[OrderTable.pricePerItemMicros] = placement.reward.cents * MICROS_IN_CENT / placement.amount
                statement[OrderTable.status] = OrderStatus.OPENING
                statement[OrderTable.createdAt] = placement.createdAt.toEpochMilliseconds()
                statement[OrderTable.expiresAt] = placement.expiresAt.toEpochMilliseconds()
            }
            val operationId = OperationTable.insertAndGetId { statement ->
                statement[OperationTable.kind] = OrderOperation.Kind.PLACEMENT
                statement[OperationTable.stage] = OrderOperation.Stage.STARTED
                statement[OperationTable.orderId] = orderId
                statement[OperationTable.playerUuid] = placement.customer.uuid.toString()
                statement[OperationTable.playerName] = placement.customer.name
                statement[OperationTable.item] = placement.item.value
                statement[OperationTable.itemAmount] = placement.amount
                statement[OperationTable.moneyCents] = placement.reward.cents + placement.commission.cents
                statement[OperationTable.startedAt] = placement.createdAt.toEpochMilliseconds()
            }
            OperationTable.selectAll()
                .where { OperationTable.id eq operationId }
                .first()
                .toOperation()
        }
    }

    override suspend fun startDelivery(request: DeliveryRequest): Result<OrderOperation> {
        return query("startDelivery") {
            val order = OrderTable.selectAll()
                .where { OrderTable.id eq request.orderId.value }
                .firstOrNull()
                ?.toOrder()
                ?: throw OrderStorageError.OrderNotActive()
            val paidTotal = OperationTable.moneyCents.sum()
            val serverPaidCents = OperationTable.innerJoin(OrderTable)
                .select(paidTotal)
                .where { OperationTable.playerUuid eq request.performer.uuid.toString() }
                .andWhere { OperationTable.kind eq OrderOperation.Kind.DELIVERY }
                .andWhere { OperationTable.stage neq OrderOperation.Stage.REVERTED }
                .andWhere { OperationTable.startedAt greaterEq request.serverPayoutLimit.since.toEpochMilliseconds() }
                .andWhere { OrderTable.serverKey.isNotNull() }
                .firstOrNull()
                ?.get(paidTotal)
                ?: 0
            val payoutLeft = when (order.customer) {
                is OrderCustomer.Player -> order.computeRefund()
                is OrderCustomer.Server ->
                    request.serverPayoutLimit.money.cents
                        .minus(serverPaidCents)
                        .coerceAtLeast(0)
                        .let(::Money)
            }
            val itemAmount = computeAffordableAmount(
                order = order,
                wantedAmount = request.amount,
                payoutLimit = payoutLeft
            )
            val refusal = findDeliveryRefusal(order, request)
                ?: OrderStorageError.ServerPayoutLimitReached(request.serverPayoutLimit.money)
                    .takeIf { itemAmount == 0 }
            if (refusal != null) throw refusal
            val payout = order.computePayout(itemAmount)
            val acceptedOrder = order.acceptDelivery(itemAmount, payout)
            OrderTable.update({ OrderTable.id eq order.id.value }) { statement ->
                statement[OrderTable.acceptedAmount] = acceptedOrder.acceptedAmount
                statement[OrderTable.paidCents] = acceptedOrder.paid.cents
            }
            val operationId = OperationTable.insertAndGetId { statement ->
                statement[OperationTable.kind] = OrderOperation.Kind.DELIVERY
                statement[OperationTable.stage] = OrderOperation.Stage.STARTED
                statement[OperationTable.orderId] = order.id.value
                statement[OperationTable.playerUuid] = request.performer.uuid.toString()
                statement[OperationTable.playerName] = request.performer.name
                statement[OperationTable.item] = order.item.value
                statement[OperationTable.itemAmount] = itemAmount
                statement[OperationTable.moneyCents] = payout.cents
                statement[OperationTable.startedAt] = request.requestedAt.toEpochMilliseconds()
            }
            OperationTable.selectAll()
                .where { OperationTable.id eq operationId }
                .first()
                .toOperation()
        }
    }

    override suspend fun startRefund(request: RefundRequest): Result<OrderOperation> {
        return query("startRefund") {
            val order = OrderTable.selectAll()
                .where { OrderTable.id eq request.orderId.value }
                .andWhere { OrderTable.status eq OrderStatus.ACTIVE }
                .firstOrNull()
                ?.toOrder()
            val customer = order?.customer?.tryCast<OrderCustomer.Player>()?.player
            if (order == null || customer == null) throw OrderStorageError.OrderNotActive()
            if (order.isBusy()) throw OrderStorageError.OrderBusy()
            OrderTable.update(
                where = { OrderTable.id eq order.id.value },
                body = { statement -> statement[OrderTable.status] = request.closedStatus }
            )
            val operationId = OperationTable.insertAndGetId { statement ->
                statement[OperationTable.kind] = OrderOperation.Kind.REFUND
                statement[OperationTable.stage] = OrderOperation.Stage.STARTED
                statement[OperationTable.orderId] = order.id.value
                statement[OperationTable.playerUuid] = customer.uuid.toString()
                statement[OperationTable.playerName] = customer.name
                statement[OperationTable.item] = order.item.value
                statement[OperationTable.itemAmount] = 0
                statement[OperationTable.moneyCents] = order.computeRefund().cents
                statement[OperationTable.startedAt] = request.requestedAt.toEpochMilliseconds()
            }
            OperationTable.selectAll()
                .where { OperationTable.id eq operationId }
                .first()
                .toOperation()
        }
    }

    override suspend fun startCollection(request: CollectionRequest): Result<OrderOperation> {
        return query("startCollection") {
            val updatedRows = StoredItemTable.update(
                where = {
                    StoredItemTable.ownerUuid
                        .eq(request.owner.uuid.toString())
                        .and(StoredItemTable.item eq request.item.value)
                        .and(StoredItemTable.amount greaterEq request.amount)
                },
                body = { statement -> statement[StoredItemTable.amount] = StoredItemTable.amount - request.amount }
            )
            if (updatedRows == 0) throw OrderStorageError.NotEnoughStored()
            StoredItemTable.deleteWhere {
                StoredItemTable.ownerUuid
                    .eq(request.owner.uuid.toString())
                    .and(StoredItemTable.amount eq 0)
            }
            val operationId = OperationTable.insertAndGetId { statement ->
                statement[OperationTable.kind] = OrderOperation.Kind.COLLECTION
                statement[OperationTable.stage] = OrderOperation.Stage.STARTED
                statement[OperationTable.orderId] = null
                statement[OperationTable.playerUuid] = request.owner.uuid.toString()
                statement[OperationTable.playerName] = request.owner.name
                statement[OperationTable.item] = request.item.value
                statement[OperationTable.itemAmount] = request.amount
                statement[OperationTable.moneyCents] = 0
                statement[OperationTable.startedAt] = request.requestedAt.toEpochMilliseconds()
            }
            OperationTable.selectAll()
                .where { OperationTable.id eq operationId }
                .first()
                .toOperation()
        }
    }

    override suspend fun markItemsTaken(id: OperationId): Result<Unit> {
        return query("markItemsTaken") {
            OperationTable.update(
                where = { OperationTable.id eq id.value },
                body = { statement -> statement[OperationTable.stage] = OrderOperation.Stage.ITEMS_TAKEN }
            )
        }
    }

    override suspend fun finish(id: OperationId, finishedAt: Instant): Result<OperationOutcome> {
        return query("finish") {
            val operation = OperationTable.selectAll()
                .where { OperationTable.id eq id.value }
                .andWhere { OperationTable.stage inList unfinishedStages }
                .firstOrNull()
                ?.toOperation()
                ?: throw OrderStorageError.OperationClosed()
            val order = OrderTable.selectAll()
                .where { OrderTable.id eq operation.orderId?.value }
                .firstOrNull()
                ?.toOrder()
                ?.finish(operation)
            if (order != null) {
                OrderTable.update({ OrderTable.id eq order.id.value }) { statement ->
                    statement[OrderTable.acceptedAmount] = order.acceptedAmount
                    statement[OrderTable.deliveredAmount] = order.deliveredAmount
                    statement[OrderTable.paidCents] = order.paid.cents
                    statement[OrderTable.status] = order.status
                }
            }
            val customer = order?.customer?.tryCast<OrderCustomer.Player>()?.player
            if (order != null && operation.kind == OrderOperation.Kind.DELIVERY) {
                DeliveryTable.insert { statement ->
                    statement[DeliveryTable.orderId] = order.id.value
                    statement[DeliveryTable.customerUuid] = customer?.uuid?.toString()
                    statement[DeliveryTable.performerUuid] = operation.player.uuid.toString()
                    statement[DeliveryTable.performerName] = operation.player.name
                    statement[DeliveryTable.item] = operation.item.value
                    statement[DeliveryTable.amount] = operation.itemAmount
                    statement[DeliveryTable.paidCents] = operation.money.cents
                    statement[DeliveryTable.deliveredAt] = finishedAt.toEpochMilliseconds()
                }
            }
            if (customer != null && operation.kind == OrderOperation.Kind.DELIVERY) {
                val updatedRows = StoredItemTable.update({
                    StoredItemTable.ownerUuid
                        .eq(customer.uuid.toString())
                        .and(StoredItemTable.item eq operation.item.value)
                }) { statement ->
                    statement[StoredItemTable.amount] = StoredItemTable.amount + operation.itemAmount
                }
                if (updatedRows == 0) {
                    StoredItemTable.insert { statement ->
                        statement[StoredItemTable.ownerUuid] = customer.uuid.toString()
                        statement[StoredItemTable.item] = operation.item.value
                        statement[StoredItemTable.amount] = operation.itemAmount
                    }
                }
            }
            OperationTable.update({ OperationTable.id eq id.value }) { statement ->
                statement[OperationTable.stage] = OrderOperation.Stage.FINISHED
                statement[OperationTable.isDisputed] = false
                statement[OperationTable.finishedAt] = finishedAt.toEpochMilliseconds()
            }
            OperationOutcome(operation.copy(stage = OrderOperation.Stage.FINISHED, isDisputed = false), order)
        }
    }

    override suspend fun finishCollection(
        id: OperationId,
        givenAmount: Int,
        finishedAt: Instant
    ): Result<OperationOutcome> {
        return query("finishCollection") {
            val operation = OperationTable.selectAll()
                .where { OperationTable.id eq id.value }
                .andWhere { OperationTable.stage inList unfinishedStages }
                .firstOrNull()
                ?.toOperation()
                ?: throw OrderStorageError.OperationClosed()
            val leftAmount = operation.itemAmount - givenAmount
            if (leftAmount > 0) {
                val updatedRows = StoredItemTable.update({
                    StoredItemTable.ownerUuid
                        .eq(operation.player.uuid.toString())
                        .and(StoredItemTable.item eq operation.item.value)
                }) { statement ->
                    statement[StoredItemTable.amount] = StoredItemTable.amount + leftAmount
                }
                if (updatedRows == 0) {
                    StoredItemTable.insert { statement ->
                        statement[StoredItemTable.ownerUuid] = operation.player.uuid.toString()
                        statement[StoredItemTable.item] = operation.item.value
                        statement[StoredItemTable.amount] = leftAmount
                    }
                }
            }
            OperationTable.update({ OperationTable.id eq id.value }) { statement ->
                statement[OperationTable.stage] = OrderOperation.Stage.FINISHED
                statement[OperationTable.isDisputed] = false
                statement[OperationTable.itemAmount] = givenAmount
                statement[OperationTable.finishedAt] = finishedAt.toEpochMilliseconds()
            }
            OperationOutcome(
                operation = operation.copy(
                    stage = OrderOperation.Stage.FINISHED,
                    isDisputed = false,
                    itemAmount = givenAmount
                ),
                order = null
            )
        }
    }

    override suspend fun revert(
        id: OperationId,
        isItemReturned: Boolean,
        finishedAt: Instant
    ): Result<OperationOutcome> {
        return query("revert") {
            val operation = OperationTable.selectAll()
                .where { OperationTable.id eq id.value }
                .andWhere { OperationTable.stage inList unfinishedStages }
                .firstOrNull()
                ?.toOperation()
                ?: throw OrderStorageError.OperationClosed()
            val order = OrderTable.selectAll()
                .where { OrderTable.id eq operation.orderId?.value }
                .firstOrNull()
                ?.toOrder()
                ?.revert(operation)
            if (order != null) {
                OrderTable.update({ OrderTable.id eq order.id.value }) { statement ->
                    statement[OrderTable.acceptedAmount] = order.acceptedAmount
                    statement[OrderTable.deliveredAmount] = order.deliveredAmount
                    statement[OrderTable.paidCents] = order.paid.cents
                    statement[OrderTable.status] = order.status
                }
            }
            if (isItemReturned) {
                val updatedRows = StoredItemTable.update({
                    StoredItemTable.ownerUuid
                        .eq(operation.player.uuid.toString())
                        .and(StoredItemTable.item eq operation.item.value)
                }) { statement ->
                    statement[StoredItemTable.amount] = StoredItemTable.amount + operation.itemAmount
                }
                if (updatedRows == 0) {
                    StoredItemTable.insert { statement ->
                        statement[StoredItemTable.ownerUuid] = operation.player.uuid.toString()
                        statement[StoredItemTable.item] = operation.item.value
                        statement[StoredItemTable.amount] = operation.itemAmount
                    }
                }
            }
            OperationTable.update({ OperationTable.id eq id.value }) { statement ->
                statement[OperationTable.stage] = OrderOperation.Stage.REVERTED
                statement[OperationTable.isDisputed] = false
                statement[OperationTable.finishedAt] = finishedAt.toEpochMilliseconds()
            }
            OperationOutcome(operation.copy(stage = OrderOperation.Stage.REVERTED, isDisputed = false), order)
        }
    }

    override suspend fun dispute(id: OperationId): Result<Unit> {
        return query("dispute") {
            OperationTable.update(
                where = { OperationTable.id eq id.value },
                body = { statement -> statement[OperationTable.isDisputed] = true }
            )
        }
    }

    companion object {
        private const val MICROS_IN_CENT = 10_000L
    }
}
