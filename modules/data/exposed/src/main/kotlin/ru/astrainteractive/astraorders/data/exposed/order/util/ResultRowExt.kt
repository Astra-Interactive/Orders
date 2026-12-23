package ru.astrainteractive.astraorders.data.exposed.order.util

import org.jetbrains.exposed.v1.core.ResultRow
import ru.astrainteractive.astraorders.data.dao.order.model.DeliveryId
import ru.astrainteractive.astraorders.data.dao.order.model.ItemKey
import ru.astrainteractive.astraorders.data.dao.order.model.Money
import ru.astrainteractive.astraorders.data.dao.order.model.OperationId
import ru.astrainteractive.astraorders.data.dao.order.model.Order
import ru.astrainteractive.astraorders.data.dao.order.model.OrderCustomer
import ru.astrainteractive.astraorders.data.dao.order.model.OrderDelivery
import ru.astrainteractive.astraorders.data.dao.order.model.OrderId
import ru.astrainteractive.astraorders.data.dao.order.model.OrderOperation
import ru.astrainteractive.astraorders.data.dao.order.model.OrderPlayer
import ru.astrainteractive.astraorders.data.dao.order.model.ServerOrderKey
import ru.astrainteractive.astraorders.data.dao.order.model.StoredItem
import ru.astrainteractive.astraorders.data.exposed.order.table.DeliveryTable
import ru.astrainteractive.astraorders.data.exposed.order.table.OperationTable
import ru.astrainteractive.astraorders.data.exposed.order.table.OrderTable
import ru.astrainteractive.astraorders.data.exposed.order.table.StoredItemTable
import java.util.UUID
import kotlin.time.Instant

private fun ResultRow.toCustomer(): OrderCustomer {
    val serverKey = this[OrderTable.serverKey]
    if (serverKey != null) return OrderCustomer.Server(ServerOrderKey(serverKey))
    val player = OrderPlayer(
        uuid = UUID.fromString(this[OrderTable.customerUuid]),
        name = this[OrderTable.customerName].orEmpty()
    )
    return OrderCustomer.Player(player)
}

internal fun ResultRow.toOrder(): Order {
    return Order(
        id = OrderId(this[OrderTable.id].value),
        customer = toCustomer(),
        item = ItemKey(this[OrderTable.item]),
        amount = this[OrderTable.amount],
        reward = Money(this[OrderTable.rewardCents]),
        acceptedAmount = this[OrderTable.acceptedAmount],
        deliveredAmount = this[OrderTable.deliveredAmount],
        paid = Money(this[OrderTable.paidCents]),
        status = this[OrderTable.status],
        createdAt = Instant.fromEpochMilliseconds(this[OrderTable.createdAt]),
        expiresAt = Instant.fromEpochMilliseconds(this[OrderTable.expiresAt])
    )
}

internal fun ResultRow.toOperation(): OrderOperation {
    return OrderOperation(
        id = OperationId(this[OperationTable.id].value),
        kind = this[OperationTable.kind],
        stage = this[OperationTable.stage],
        orderId = this[OperationTable.orderId]?.value?.let(::OrderId),
        player = OrderPlayer(
            uuid = UUID.fromString(this[OperationTable.playerUuid]),
            name = this[OperationTable.playerName]
        ),
        item = ItemKey(this[OperationTable.item]),
        itemAmount = this[OperationTable.itemAmount],
        money = Money(this[OperationTable.moneyCents]),
        isDisputed = this[OperationTable.isDisputed],
        startedAt = Instant.fromEpochMilliseconds(this[OperationTable.startedAt])
    )
}

internal fun ResultRow.toDelivery(): OrderDelivery {
    return OrderDelivery(
        id = DeliveryId(this[DeliveryTable.id].value),
        orderId = OrderId(this[DeliveryTable.orderId].value),
        performer = OrderPlayer(
            uuid = UUID.fromString(this[DeliveryTable.performerUuid]),
            name = this[DeliveryTable.performerName]
        ),
        item = ItemKey(this[DeliveryTable.item]),
        amount = this[DeliveryTable.amount],
        paid = Money(this[DeliveryTable.paidCents]),
        deliveredAt = Instant.fromEpochMilliseconds(this[DeliveryTable.deliveredAt])
    )
}

internal fun ResultRow.toStoredItem(): StoredItem {
    return StoredItem(
        item = ItemKey(this[StoredItemTable.item]),
        amount = this[StoredItemTable.amount]
    )
}
