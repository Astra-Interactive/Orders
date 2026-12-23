package ru.astrainteractive.astraorders.gui.api.storage.component

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import ru.astrainteractive.astralibs.coroutines.withTimings
import ru.astrainteractive.astralibs.server.player.OnlineKPlayer
import ru.astrainteractive.astraorders.data.dao.order.api.StoredItemRepository
import ru.astrainteractive.astraorders.data.dao.order.model.StoredItem
import ru.astrainteractive.astraorders.gui.api.action.component.PlayerActionComponent
import ru.astrainteractive.astraorders.gui.api.util.computePages
import ru.astrainteractive.astraorders.order.api.api.ItemCatalog
import ru.astrainteractive.klibs.mikro.core.coroutines.CoroutineFeature
import ru.astrainteractive.klibs.mikro.core.logging.JUtiltLogger
import ru.astrainteractive.klibs.mikro.core.logging.Logger

internal class DefaultStorageComponent(
    private val player: OnlineKPlayer,
    private val storedItemRepository: StoredItemRepository,
    private val itemCatalog: ItemCatalog,
    private val playerActionComponent: PlayerActionComponent
) : StorageComponent,
    CoroutineFeature by CoroutineFeature.IO.withTimings(),
    Logger by JUtiltLogger("AstraOrders-StorageComponent").withoutParentHandlers() {
    private val mutex = Mutex()

    override val model = MutableStateFlow(
        StorageComponent.Model(
            items = emptyList(),
            page = 0,
            pages = 1
        )
    )

    private suspend fun load(page: Int) {
        val items = storedItemRepository.loadStoredItems(player.uuid)
            .onFailure { t -> error(t) { "#load could not load the storage of ${player.name}" } }
            .getOrElse { _ -> return }
        val pages = computePages(items.size, StorageComponent.PAGE_SIZE)
        val shownPage = page.coerceIn(0, pages - 1)
        model.value = StorageComponent.Model(
            items = items.drop(shownPage * StorageComponent.PAGE_SIZE).take(StorageComponent.PAGE_SIZE),
            page = shownPage,
            pages = pages
        )
    }

    override fun onPageSwitched(step: Int) {
        launch { mutex.withLock { load(model.value.page + step) } }
    }

    override fun onItemTaken(storedItem: StoredItem, isAllTaken: Boolean) {
        if (mutex.isLocked) return
        val stackSize = itemCatalog.findItem(storedItem.item)?.maxStackSize ?: 1
        val amount = if (isAllTaken) storedItem.amount else storedItem.amount.coerceAtMost(stackSize)
        launch {
            mutex.withLock {
                playerActionComponent.collect(player, storedItem.copy(amount = amount))
                load(model.value.page)
            }
        }
    }

    init {
        launch { mutex.withLock { load(0) } }
    }
}
