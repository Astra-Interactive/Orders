package ru.astrainteractive.astraorders.gui.api.order.component

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.StateFlow
import ru.astrainteractive.astraorders.data.dao.order.model.Order
import ru.astrainteractive.astraorders.gui.api.order.model.OrdersQuery
import java.util.Locale
import java.util.UUID

interface OrdersComponent : CoroutineScope {
    val model: StateFlow<Model>

    fun onPageSwitched(step: Int)

    fun onSortSwitched(isBackward: Boolean)

    fun onCategorySwitched(isBackward: Boolean)

    fun onSearchChanged(search: String?)

    fun onRefreshed()

    data class Model(
        val query: OrdersQuery,
        val orders: List<Order>,
        val pages: Int
    )

    data class Viewer(
        val uuid: UUID,
        val locale: Locale
    )

    companion object {
        const val PAGE_SIZE = 45
    }
}
