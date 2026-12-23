package ru.astrainteractive.astraorders.data.exposed.order

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import org.jetbrains.exposed.v1.core.ResultRow
import org.jetbrains.exposed.v1.core.eq
import org.jetbrains.exposed.v1.jdbc.Database
import org.jetbrains.exposed.v1.jdbc.JdbcTransaction
import org.jetbrains.exposed.v1.jdbc.selectAll
import org.jetbrains.exposed.v1.jdbc.transactions.transaction
import ru.astrainteractive.astraorders.data.dao.order.api.StoredItemRepository
import ru.astrainteractive.astraorders.data.dao.order.model.OrderStorageError
import ru.astrainteractive.astraorders.data.dao.order.model.StoredItem
import ru.astrainteractive.astraorders.data.exposed.order.table.StoredItemTable
import ru.astrainteractive.astraorders.data.exposed.order.util.toStoredItem
import ru.astrainteractive.klibs.mikro.core.dispatchers.KotlinDispatchers
import ru.astrainteractive.klibs.mikro.core.logging.JUtiltLogger
import ru.astrainteractive.klibs.mikro.core.logging.Logger
import java.util.UUID

internal class ExposedStoredItemRepository(
    private val databaseFlow: Flow<Database>,
    private val dispatchers: KotlinDispatchers,
    private val mutex: Mutex
) : StoredItemRepository,
    Logger by JUtiltLogger("AstraOrders-ExposedStoredItemRepository").withoutParentHandlers() {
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

    override suspend fun loadStoredItems(owner: UUID): Result<List<StoredItem>> {
        return query("loadStoredItems") {
            StoredItemTable.selectAll()
                .where { StoredItemTable.ownerUuid eq owner.toString() }
                .map(ResultRow::toStoredItem)
        }
    }
}
