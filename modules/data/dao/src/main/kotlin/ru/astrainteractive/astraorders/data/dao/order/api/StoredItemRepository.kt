package ru.astrainteractive.astraorders.data.dao.order.api

import ru.astrainteractive.astraorders.data.dao.order.model.StoredItem
import java.util.UUID

interface StoredItemRepository {
    suspend fun loadStoredItems(owner: UUID): Result<List<StoredItem>>
}
