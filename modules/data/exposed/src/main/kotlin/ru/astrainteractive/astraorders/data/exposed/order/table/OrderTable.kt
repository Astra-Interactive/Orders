package ru.astrainteractive.astraorders.data.exposed.order.table

import org.jetbrains.exposed.v1.core.dao.id.LongIdTable
import ru.astrainteractive.astraorders.data.dao.order.model.OrderStatus

internal object OrderTable : LongIdTable("orders") {
    val customerUuid = varchar("customer_uuid", length = 36).nullable().index()
    val customerName = varchar("customer_name", length = 64).nullable()
    val serverKey = varchar("server_key", length = 64).nullable().index()
    val item = varchar("item", length = 255)
    val amount = integer("amount")
    val rewardCents = long("reward_cents")
    val pricePerItemMicros = long("price_per_item_micros")
    val acceptedAmount = integer("accepted_amount").default(0)
    val deliveredAmount = integer("delivered_amount").default(0)
    val paidCents = long("paid_cents").default(0)
    val status = enumerationByName<OrderStatus>("status", length = 16).index()
    val createdAt = long("created_at")
    val expiresAt = long("expires_at")
}
