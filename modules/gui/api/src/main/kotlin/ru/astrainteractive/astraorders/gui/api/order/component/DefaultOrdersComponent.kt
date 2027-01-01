package ru.astrainteractive.astraorders.gui.api.order.component

import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.conflate
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import ru.astrainteractive.astralibs.coroutines.withTimings
import ru.astrainteractive.astralibs.server.player.OnlineKPlayer
import ru.astrainteractive.astraorders.data.dao.order.api.OrderRepository
import ru.astrainteractive.astraorders.data.dao.order.model.ItemKey
import ru.astrainteractive.astraorders.data.dao.order.model.OrderPage
import ru.astrainteractive.astraorders.data.dao.order.model.OrderPageRequest
import ru.astrainteractive.astraorders.gui.api.order.model.OrdersQuery
import ru.astrainteractive.astraorders.gui.api.util.computePages
import ru.astrainteractive.astraorders.gui.api.util.isMatching
import ru.astrainteractive.astraorders.gui.api.util.nextAfter
import ru.astrainteractive.astraorders.order.api.api.ItemCatalog
import ru.astrainteractive.astraorders.order.api.api.ItemNameSource
import ru.astrainteractive.astraorders.order.api.api.OrderEventPublisher
import ru.astrainteractive.astraorders.order.api.model.CatalogItem
import ru.astrainteractive.klibs.mikro.core.coroutines.CoroutineFeature
import ru.astrainteractive.klibs.mikro.core.logging.JUtiltLogger
import ru.astrainteractive.klibs.mikro.core.logging.Logger
import kotlin.time.Clock
import kotlin.time.Duration.Companion.seconds

internal class DefaultOrdersComponent(
    query: OrdersQuery,
    private val player: OnlineKPlayer,
    private val orderRepository: OrderRepository,
    private val itemCatalog: ItemCatalog,
    private val itemNameSource: ItemNameSource,
    private val orderEventPublisher: OrderEventPublisher,
    private val clock: Clock
) : OrdersComponent,
    CoroutineFeature by CoroutineFeature.IO.withTimings(),
    Logger by JUtiltLogger("AstraOrders-OrdersComponent") {
    private val refreshes = MutableStateFlow(0)

    override val model = MutableStateFlow(
        OrdersComponent.Model(
            query = query,
            orders = emptyList(),
            pages = 1
        )
    )

    private fun findItems(predicate: (CatalogItem) -> Boolean): Set<ItemKey> {
        return itemCatalog.loadItems()
            .filter(predicate)
            .map(CatalogItem::key)
            .toSet()
    }

    private fun showPage(query: OrdersQuery, page: OrderPage) {
        val pages = computePages(page.totalAmount, OrdersComponent.PAGE_SIZE)
        model.update { state ->
            if (state.query != query) return@update state
            state.copy(
                query = query.copy(page = query.page.coerceAtMost(pages - 1)),
                orders = page.orders,
                pages = pages
            )
        }
    }

    private suspend fun load(query: OrdersQuery) {
        val request = OrderPageRequest(
            customer = query.customer?.uuid ?: player.uuid.takeIf { query.isOwn },
            search = query.search?.let { text ->
                val names = itemNameSource.loadNames(player.locale)
                val items = findItems { item -> item.isMatching(text, names[item.translationKey]) }
                OrderPageRequest.Search(customerName = text, items = items)
            },
            items = query.category?.let { category -> findItems { item -> item.category == category } },
            isFullHidden = !query.isOwn,
            activeAt = clock.now(),
            sort = OrderPageRequest.Sort(
                field = query.sort,
                isAscending = query.sort == OrderPageRequest.Sort.Field.EXPIRES_AT
            ),
            page = query.page,
            pageSize = OrdersComponent.PAGE_SIZE
        )
        orderRepository.loadOrderPage(request)
            .onFailure { t -> error(t) { "#load could not load orders" } }
            .onSuccess { page -> showPage(query, page) }
    }

    private fun changeQuery(change: (OrdersQuery) -> OrdersQuery) {
        model.update { state -> state.copy(query = change.invoke(state.query)) }
    }

    override fun onPageSwitched(step: Int) {
        model.update { state ->
            val page = state.query.page.plus(step).coerceIn(0, state.pages - 1)
            state.copy(query = state.query.copy(page = page))
        }
    }

    override fun onSortSwitched(isBackward: Boolean) {
        changeQuery { query ->
            query.copy(sort = Sorts.nextAfter(query.sort, isBackward), page = 0)
        }
    }

    override fun onCategorySwitched(isBackward: Boolean) {
        changeQuery { query ->
            query.copy(category = Categories.nextAfter(query.category, isBackward), page = 0)
        }
    }

    override fun onSearchChanged(search: String?) {
        changeQuery { query -> query.copy(search = search, page = 0) }
    }

    override fun onRefreshed() {
        refreshes.update { count -> count + 1 }
    }

    init {
        launch {
            model.map { state -> state.query }
                .distinctUntilChanged()
                .combine(refreshes) { state, _ -> state }
                .collectLatest(::load)
        }
        orderEventPublisher.events
            .conflate()
            .onEach {
                onRefreshed()
                delay(1.seconds)
            }
            .launchIn(this)
    }

    companion object {
        private val Sorts = OrderPageRequest.Sort.Field.entries
        private val Categories = listOf(null) + CatalogItem.Category.entries
    }
}
