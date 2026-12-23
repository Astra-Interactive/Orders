package ru.astrainteractive.astraorders.gui.api.item.component

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.StateFlow
import ru.astrainteractive.astraorders.data.dao.order.model.ItemKey
import ru.astrainteractive.astraorders.gui.api.item.model.ItemsQuery
import ru.astrainteractive.astraorders.order.api.model.CatalogItem

interface ItemsComponent : CoroutineScope {
    val model: StateFlow<Model>

    fun isAllowed(item: ItemKey): Boolean

    fun onPageSwitched(step: Int)

    fun onSortSwitched()

    fun onCategorySwitched(isBackward: Boolean)

    fun onSearchChanged(search: String?)

    data class Model(
        val query: ItemsQuery,
        val items: List<CatalogItem>,
        val pages: Int
    )

    companion object {
        const val PAGE_SIZE = 45
    }
}
