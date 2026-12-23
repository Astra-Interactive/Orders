package ru.astrainteractive.astraorders.data.exposed.order

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import org.jetbrains.exposed.v1.core.ResultRow
import org.jetbrains.exposed.v1.core.and
import org.jetbrains.exposed.v1.core.eq
import org.jetbrains.exposed.v1.core.inList
import org.jetbrains.exposed.v1.core.less
import org.jetbrains.exposed.v1.jdbc.Database
import org.jetbrains.exposed.v1.jdbc.JdbcTransaction
import org.jetbrains.exposed.v1.jdbc.andWhere
import org.jetbrains.exposed.v1.jdbc.selectAll
import org.jetbrains.exposed.v1.jdbc.transactions.transaction
import org.jetbrains.exposed.v1.jdbc.update
import ru.astrainteractive.astraorders.data.dao.order.api.DisputedOperationRepository
import ru.astrainteractive.astraorders.data.dao.order.model.OperationId
import ru.astrainteractive.astraorders.data.dao.order.model.OrderOperation
import ru.astrainteractive.astraorders.data.dao.order.model.OrderStorageError
import ru.astrainteractive.astraorders.data.exposed.order.table.OperationTable
import ru.astrainteractive.astraorders.data.exposed.order.util.toOperation
import ru.astrainteractive.klibs.mikro.core.dispatchers.KotlinDispatchers
import ru.astrainteractive.klibs.mikro.core.logging.JUtiltLogger
import ru.astrainteractive.klibs.mikro.core.logging.Logger
import kotlin.time.Instant

internal class ExposedDisputedOperationRepository(
    private val databaseFlow: Flow<Database>,
    private val dispatchers: KotlinDispatchers,
    private val mutex: Mutex
) : DisputedOperationRepository,
    Logger by JUtiltLogger("AstraOrders-ExposedDisputedOperationRepository").withoutParentHandlers() {
    private val unfinishedStages = listOf(OrderOperation.Stage.STARTED, OrderOperation.Stage.ITEMS_TAKEN)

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
        } catch (refusal: OrderStorageError) {
            Result.failure(refusal)
        } catch (throwable: Throwable) {
            error(throwable) { "$tag: Error during execution" }
            Result.failure(OrderStorageError.QueryFailed(throwable))
        }
    }

    override suspend fun loadDisputed(): Result<List<OrderOperation>> {
        return query("loadDisputed") {
            OperationTable.selectAll()
                .where { OperationTable.isDisputed eq true }
                .andWhere { OperationTable.stage inList unfinishedStages }
                .orderBy(OperationTable.id)
                .map(ResultRow::toOperation)
        }
    }

    override suspend fun disputeUnfinished(startedBefore: Instant): Result<List<OrderOperation>> {
        return query("disputeUnfinished") {
            OperationTable.update(
                where = {
                    OperationTable.stage
                        .inList(unfinishedStages)
                        .and(OperationTable.startedAt less startedBefore.toEpochMilliseconds())
                },
                body = { statement -> statement[OperationTable.isDisputed] = true }
            )
            OperationTable.selectAll()
                .where { OperationTable.isDisputed eq true }
                .andWhere { OperationTable.stage inList unfinishedStages }
                .orderBy(OperationTable.id)
                .map(ResultRow::toOperation)
        }
    }

    override suspend fun claim(id: OperationId): Result<OrderOperation> {
        return query("claim") {
            val operation = OperationTable.selectAll()
                .where { OperationTable.id eq id.value }
                .andWhere { OperationTable.stage inList unfinishedStages }
                .andWhere { OperationTable.isDisputed eq true }
                .firstOrNull()
                ?.toOperation()
                ?: throw OrderStorageError.OperationClosed()
            OperationTable.update(
                where = { OperationTable.id eq id.value },
                body = { statement -> statement[OperationTable.isDisputed] = false }
            )
            operation
        }
    }
}
