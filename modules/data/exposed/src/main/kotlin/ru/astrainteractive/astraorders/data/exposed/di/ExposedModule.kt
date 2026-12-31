package ru.astrainteractive.astraorders.data.exposed.di

import com.charleskorn.kaml.YamlException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.retryWhen
import kotlinx.coroutines.flow.shareIn
import kotlinx.coroutines.sync.Mutex
import kotlinx.serialization.StringFormat
import org.jetbrains.exposed.v1.jdbc.Database
import org.jetbrains.exposed.v1.jdbc.SchemaUtils
import org.jetbrains.exposed.v1.jdbc.transactions.TransactionManager
import org.jetbrains.exposed.v1.jdbc.transactions.transaction
import ru.astrainteractive.astralibs.lifecycle.Lifecycle
import ru.astrainteractive.astralibs.util.parse
import ru.astrainteractive.astralibs.util.parseOrWriteIntoDefault
import ru.astrainteractive.astraorders.data.dao.order.api.DisputedOperationRepository
import ru.astrainteractive.astraorders.data.dao.order.api.OrderDeliveryRepository
import ru.astrainteractive.astraorders.data.dao.order.api.OrderOperationRepository
import ru.astrainteractive.astraorders.data.dao.order.api.OrderRepository
import ru.astrainteractive.astraorders.data.dao.order.api.StoredItemRepository
import ru.astrainteractive.astraorders.data.dao.order.di.OrderDataModule
import ru.astrainteractive.astraorders.data.exposed.model.DatabaseConfig
import ru.astrainteractive.astraorders.data.exposed.order.ExposedDisputedOperationRepository
import ru.astrainteractive.astraorders.data.exposed.order.ExposedOrderDeliveryRepository
import ru.astrainteractive.astraorders.data.exposed.order.ExposedOrderOperationRepository
import ru.astrainteractive.astraorders.data.exposed.order.ExposedOrderRepository
import ru.astrainteractive.astraorders.data.exposed.order.ExposedStoredItemRepository
import ru.astrainteractive.astraorders.data.exposed.order.table.DeliveryTable
import ru.astrainteractive.astraorders.data.exposed.order.table.OperationTable
import ru.astrainteractive.astraorders.data.exposed.order.table.OrderTable
import ru.astrainteractive.astraorders.data.exposed.order.table.StoredItemTable
import ru.astrainteractive.klibs.kstorage.api.asStateFlowMutableKrate
import ru.astrainteractive.klibs.kstorage.api.impl.DefaultMutableKrate
import ru.astrainteractive.klibs.mikro.core.dispatchers.KotlinDispatchers
import ru.astrainteractive.klibs.mikro.core.logging.JUtiltLogger
import ru.astrainteractive.klibs.mikro.core.logging.Logger
import ru.astrainteractive.klibs.mikro.core.util.tryCast
import ru.astrainteractive.klibs.mikro.exposed.model.DatabaseConfiguration
import ru.astrainteractive.klibs.mikro.exposed.util.connectAsFlow
import java.io.File
import java.sql.Connection
import kotlin.time.Duration.Companion.seconds

class ExposedModule(
    dispatchers: KotlinDispatchers,
    yamlStringFormat: StringFormat,
    dataFolder: File,
    ioScope: CoroutineScope
) : OrderDataModule,
    Logger by JUtiltLogger("AstraOrders-ExposedModule") {
    private val configFile = dataFolder.resolve("database.yaml")

    private val dbConfig = DefaultMutableKrate(
        factory = { buildDefaultConfig(dataFolder) },
        loader = {
            yamlStringFormat.parseOrWriteIntoDefault(file = configFile, default = { buildDefaultConfig(dataFolder) })
        }
    ).asStateFlowMutableKrate()

    private val mutex = Mutex()

    private val databaseFlow: Flow<Database> = dbConfig.cachedStateFlow
        .map(::databaseConfiguration)
        .connectAsFlow(mutex)
        .onEach { database ->
            TransactionManager.managerFor(database).defaultIsolationLevel = Connection.TRANSACTION_SERIALIZABLE
            transaction(database) {
                SchemaUtils.create(
                    OrderTable,
                    OperationTable,
                    DeliveryTable,
                    StoredItemTable
                )
            }
        }
        .retryWhen { t, _ ->
            error(t) { "Could not open the database, retrying" }
            delay(5.seconds)
            true
        }
        .shareIn(
            scope = ioScope,
            started = SharingStarted.Eagerly,
            replay = 1
        )

    override val orderRepository: OrderRepository = ExposedOrderRepository(
        databaseFlow = databaseFlow,
        dispatchers = dispatchers,
        mutex = mutex
    )

    override val orderOperationRepository: OrderOperationRepository = ExposedOrderOperationRepository(
        databaseFlow = databaseFlow,
        dispatchers = dispatchers,
        mutex = mutex
    )

    override val disputedOperationRepository: DisputedOperationRepository = ExposedDisputedOperationRepository(
        databaseFlow = databaseFlow,
        dispatchers = dispatchers,
        mutex = mutex
    )

    override val storedItemRepository: StoredItemRepository = ExposedStoredItemRepository(
        databaseFlow = databaseFlow,
        dispatchers = dispatchers,
        mutex = mutex
    )

    override val orderDeliveryRepository: OrderDeliveryRepository = ExposedOrderDeliveryRepository(
        databaseFlow = databaseFlow,
        dispatchers = dispatchers,
        mutex = mutex
    )

    @Suppress("TrivialLambdaReference")
    val lifecycle: Lifecycle by lazy {
        Lifecycle.Lambda(
            onReload = {
                yamlStringFormat.parse<DatabaseConfig>(configFile)
                    .onSuccess { config -> dbConfig.save(config) }
                    .onFailure { t ->
                        val place = t.tryCast<YamlException>()?.run { " at line $line, column $column" }.orEmpty()
                        error { "Could not read ${configFile.name}, settings are kept: ${t::class.simpleName}$place" }
                    }
            }
        )
    }

    private fun buildDefaultConfig(dataFolder: File): DatabaseConfig {
        val path = dataFolder.resolve("database").absolutePath
        return DatabaseConfig(DatabaseConfiguration.H2(path))
    }

    private fun databaseConfiguration(config: DatabaseConfig): DatabaseConfiguration {
        return config.configuration
    }
}
