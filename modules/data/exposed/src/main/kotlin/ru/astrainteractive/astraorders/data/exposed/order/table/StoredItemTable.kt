package ru.astrainteractive.astraorders.data.exposed.order.table

import org.jetbrains.exposed.v1.core.dao.id.LongIdTable

internal object StoredItemTable : LongIdTable("stored_items") {
    val ownerUuid = varchar("owner_uuid", length = 36)
    val item = varchar("item", length = 255)
    val amount = integer("amount")

    init {
        uniqueIndex(ownerUuid, item)
    }
}
