package ru.astrainteractive.astraorders.data.dao.order.model

import java.util.UUID
import kotlin.time.Instant

data class OrderPageRequest(
    val customer: UUID?,
    val search: Search?,
    val items: Set<ItemKey>?,
    val isFullHidden: Boolean,
    val activeAt: Instant,
    val sort: Sort,
    val page: Int,
    val pageSize: Int
) {
    data class Search(
        val customerName: String,
        val items: Set<ItemKey>
    )

    data class Sort(
        val field: Field,
        val isAscending: Boolean
    ) {
        enum class Field {
            CREATED_AT,
            EXPIRES_AT,
            REWARD,
            PRICE_PER_ITEM,
            DELIVERED
        }
    }
}
