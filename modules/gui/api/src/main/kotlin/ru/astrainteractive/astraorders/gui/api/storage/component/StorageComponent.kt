package ru.astrainteractive.astraorders.gui.api.storage.component

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.StateFlow
import ru.astrainteractive.astraorders.data.dao.order.model.StoredItem

interface StorageComponent : CoroutineScope {
    val model: StateFlow<Model>

    fun onPageSwitched(step: Int)

    fun onItemTaken(storedItem: StoredItem, isAllTaken: Boolean)

    data class Model(
        val items: List<StoredItem>,
        val page: Int,
        val pages: Int
    )

    companion object {
        const val PAGE_SIZE = 45
    }
}
