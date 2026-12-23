package ru.astrainteractive.astraorders.data.exposed.order.table

import org.jetbrains.exposed.v1.core.dao.id.LongIdTable
import ru.astrainteractive.astraorders.data.dao.order.model.OrderOperation

internal object OperationTable : LongIdTable("order_operations") {
    val kind = enumerationByName<OrderOperation.Kind>("kind", length = 16)
    val stage = enumerationByName<OrderOperation.Stage>("stage", length = 16).index()
    val orderId = optReference("order_id", OrderTable)
    val playerUuid = varchar("player_uuid", length = 36).index()
    val playerName = varchar("player_name", length = 64)
    val item = varchar("item", length = 255)
    val itemAmount = integer("item_amount")
    val moneyCents = long("money_cents")
    val isDisputed = bool("is_disputed").default(false)
    val startedAt = long("started_at")
    val finishedAt = long("finished_at").nullable()
}
