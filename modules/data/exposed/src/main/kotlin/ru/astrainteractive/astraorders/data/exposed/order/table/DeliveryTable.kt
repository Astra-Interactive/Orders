package ru.astrainteractive.astraorders.data.exposed.order.table

import org.jetbrains.exposed.v1.core.dao.id.LongIdTable

internal object DeliveryTable : LongIdTable("order_deliveries") {
    val orderId = reference("order_id", OrderTable)
    val customerUuid = varchar("customer_uuid", length = 36).nullable().index()
    val performerUuid = varchar("performer_uuid", length = 36).index()
    val performerName = varchar("performer_name", length = 64)
    val item = varchar("item", length = 255)
    val amount = integer("amount")
    val paidCents = long("paid_cents")
    val deliveredAt = long("delivered_at")
    val isSeen = bool("is_seen").default(false)
}
