package ru.astrainteractive.astraorders.gui.api.item.component

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import ru.astrainteractive.astralibs.coroutines.withTimings
import ru.astrainteractive.astralibs.server.player.OnlineKPlayer
import ru.astrainteractive.astraorders.core.settings.model.PluginConfig
import ru.astrainteractive.astraorders.data.dao.order.model.ItemKey
import ru.astrainteractive.astraorders.gui.api.item.model.ItemsQuery
import ru.astrainteractive.astraorders.gui.api.util.computePages
import ru.astrainteractive.astraorders.gui.api.util.nextAfter
import ru.astrainteractive.astraorders.itemsearch.api.ItemSearch
import ru.astrainteractive.astraorders.itemsearch.util.toLanguageCode
import ru.astrainteractive.astraorders.order.api.api.ItemCatalog
import ru.astrainteractive.astraorders.order.api.model.CatalogItem
import ru.astrainteractive.astraorders.order.api.util.isItemAllowed
import ru.astrainteractive.klibs.kstorage.api.CachedKrate
import ru.astrainteractive.klibs.kstorage.api.getValue
import ru.astrainteractive.klibs.mikro.core.coroutines.CoroutineFeature

internal class DefaultItemsComponent(
    query: ItemsQuery,
    private val player: OnlineKPlayer,
    private val itemCatalog: ItemCatalog,
    private val itemSearch: ItemSearch,
    configKrate: CachedKrate<PluginConfig>
) : ItemsComponent, CoroutineFeature by CoroutineFeature.IO.withTimings() {
    private val config by configKrate
    private val allowedItems by lazy {
        itemCatalog.loadItems().filter { item -> config.order.isItemAllowed(item.key) }
    }

    override val model = MutableStateFlow(
        ItemsComponent.Model(
            query = query,
            items = emptyList(),
            pages = 1
        )
    )

    private suspend fun findItems(query: ItemsQuery): List<CatalogItem> {
        val items = allowedItems.filter { item -> query.category == null || item.category == query.category }
        val search = query.search ?: return items
        val found = itemSearch.search(search, player.locale.toLanguageCode()).map { item -> ItemKey(item.key) }.toSet()
        return items.filter { item -> item.key in found }
    }

    private suspend fun load(query: ItemsQuery) {
        val items = findItems(query)
        val sortedItems = if (query.isDescending) items.asReversed() else items
        model.update { state ->
            if (state.query != query) return@update state
            state.copy(
                items = sortedItems.drop(query.page * ItemsComponent.PAGE_SIZE).take(ItemsComponent.PAGE_SIZE),
                pages = computePages(sortedItems.size, ItemsComponent.PAGE_SIZE)
            )
        }
    }

    private fun changeQuery(change: (ItemsQuery) -> ItemsQuery) {
        model.update { state -> state.copy(query = change.invoke(state.query)) }
    }

    override fun isAllowed(item: ItemKey): Boolean {
        return itemCatalog.findItem(item) != null && config.order.isItemAllowed(item)
    }

    override fun onPageSwitched(step: Int) {
        model.update { state ->
            val page = state.query.page.plus(step).coerceIn(0, state.pages - 1)
            state.copy(query = state.query.copy(page = page))
        }
    }

    override fun onSortSwitched() {
        changeQuery { query -> query.copy(isDescending = !query.isDescending, page = 0) }
    }

    override fun onCategorySwitched(isBackward: Boolean) {
        changeQuery { query ->
            query.copy(category = Categories.nextAfter(query.category, isBackward), page = 0)
        }
    }

    override fun onSearchChanged(search: String?) {
        changeQuery { query -> query.copy(search = search, page = 0) }
    }

    init {
        launch {
            model.map { state -> state.query }
                .distinctUntilChanged()
                .collectLatest(::load)
        }
    }

    companion object {
        private val Categories = listOf(null) + CatalogItem.Category.entries
    }
}
