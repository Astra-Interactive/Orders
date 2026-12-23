package ru.astrainteractive.astraorders.order.api.api

import ru.astrainteractive.astraorders.data.dao.order.model.ItemKey
import java.util.UUID

interface PlayerInventoryBridge {
    suspend fun countItems(player: UUID, item: ItemKey): Int

    suspend fun takeItems(
        player: UUID,
        item: ItemKey,
        amount: Int
    ): Result<Boolean>

    suspend fun giveItems(
        player: UUID,
        item: ItemKey,
        amount: Int
    ): Result<Int>
}
