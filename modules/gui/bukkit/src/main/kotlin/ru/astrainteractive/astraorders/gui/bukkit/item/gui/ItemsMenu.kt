package ru.astrainteractive.astraorders.gui.bukkit.item.gui

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import net.kyori.adventure.text.Component
import org.bukkit.event.inventory.InventoryClickEvent
import org.bukkit.event.inventory.InventoryOpenEvent
import ru.astrainteractive.astralibs.coroutines.withTimings
import ru.astrainteractive.astralibs.menu.core.setInventorySlot
import ru.astrainteractive.astralibs.menu.inventory.api.InventoryMenu
import ru.astrainteractive.astralibs.menu.inventory.model.InventorySize
import ru.astrainteractive.astralibs.menu.layout.mapSlotsNotNullIndexed
import ru.astrainteractive.astralibs.menu.slot.InventorySlot
import ru.astrainteractive.astraorders.data.dao.order.model.ItemKey
import ru.astrainteractive.astraorders.gui.api.item.component.ItemsComponent
import ru.astrainteractive.astraorders.gui.api.order.util.buildOrdersQuery
import ru.astrainteractive.astraorders.gui.api.router.api.GuiRouter
import ru.astrainteractive.astraorders.gui.bukkit.button.api.ButtonItemResolver
import ru.astrainteractive.astraorders.gui.bukkit.context.api.MenuContext
import ru.astrainteractive.astraorders.gui.bukkit.model.MenuSlotKey
import ru.astrainteractive.astraorders.gui.bukkit.slot.backButton
import ru.astrainteractive.astraorders.gui.bukkit.slot.borderButton
import ru.astrainteractive.astraorders.gui.bukkit.slot.button
import ru.astrainteractive.astraorders.gui.bukkit.slot.nextPageButton
import ru.astrainteractive.astraorders.gui.bukkit.slot.optionButton
import ru.astrainteractive.astraorders.gui.bukkit.slot.previousPageButton
import ru.astrainteractive.astraorders.gui.bukkit.slot.searchButton
import ru.astrainteractive.astraorders.gui.bukkit.util.buildCategoryOptions
import ru.astrainteractive.astraorders.gui.bukkit.util.buildNameOptions
import ru.astrainteractive.astraorders.gui.bukkit.util.toItemStack
import ru.astrainteractive.astraorders.gui.bukkit.util.toPagedLayout
import ru.astrainteractive.astraorders.order.api.model.CatalogItem
import ru.astrainteractive.astraorders.order.api.util.resolveItemName
import ru.astrainteractive.klibs.mikro.core.coroutines.CoroutineFeature

internal class ItemsMenu(
    private val context: MenuContext,
    private val component: ItemsComponent,
    private val router: GuiRouter,
    private val buttonItemResolver: ButtonItemResolver
) : InventoryMenu() {
    private val layout = listOf(
        MenuSlotKey.PREVIOUS,
        MenuSlotKey.BORDER,
        MenuSlotKey.SEARCH,
        MenuSlotKey.SORT,
        MenuSlotKey.BACK,
        MenuSlotKey.CATEGORY,
        MenuSlotKey.BORDER,
        MenuSlotKey.BORDER,
        MenuSlotKey.NEXT
    ).toPagedLayout()

    override val menuScope: CoroutineScope = CoroutineFeature.Default(context.dispatchers.Main).withTimings()

    override val childComponents: List<CoroutineScope> = listOf(component)

    override val inventorySize: InventorySize = InventorySize.XL

    override val title: Component = context.render(context.translation.menu.itemsTitle)

    private val route: GuiRouter.Route.Items
        get() = GuiRouter.Route.Items(context.player, component.model.value.query)

    private val borderButtons: List<InventorySlot>
        get() = layout.mapSlotsNotNull(MenuSlotKey.BORDER) { index ->
            context.borderButton(index = index, buttonItemResolver = buttonItemResolver)
        }

    private val backButton: InventorySlot
        get() = context.backButton(
            index = layout.firstIndexOf(MenuSlotKey.BACK),
            buttonItemResolver = buttonItemResolver,
            click = {
                val query = buildOrdersQuery(search = null, isOwn = false)
                router.navigate(GuiRouter.Route.Orders(context.player, query))
            }
        )

    private val previousPageButton: InventorySlot
        get() = context.previousPageButton(
            index = layout.firstIndexOf(MenuSlotKey.PREVIOUS),
            buttonItemResolver = buttonItemResolver,
            page = component.model.value.query.page - 1,
            pages = component.model.value.pages,
            click = { onPageClicked(-1) }
        )

    private val nextPageButton: InventorySlot
        get() = context.nextPageButton(
            index = layout.firstIndexOf(MenuSlotKey.NEXT),
            buttonItemResolver = buttonItemResolver,
            page = component.model.value.query.page + 1,
            pages = component.model.value.pages,
            click = { onPageClicked(1) }
        )

    private val searchButton: InventorySlot
        get() = context.searchButton(
            index = layout.firstIndexOf(MenuSlotKey.SEARCH),
            buttonItemResolver = buttonItemResolver,
            hint = context.translation.menu.searchItemHint,
            search = component.model.value.query.search,
            click = ::onSearchClicked
        )

    private val sortButton: InventorySlot
        get() = context.optionButton(
            index = layout.firstIndexOf(MenuSlotKey.SORT),
            buttonItemResolver = buttonItemResolver,
            view = context.config.buttons.sort,
            title = context.translation.sort.title,
            options = context.translation.buildNameOptions(component.model.value.query.isDescending),
            click = {
                playClick()
                component.onSortSwitched()
            }
        )

    private val categoryButton: InventorySlot
        get() = context.optionButton(
            index = layout.firstIndexOf(MenuSlotKey.CATEGORY),
            buttonItemResolver = buttonItemResolver,
            view = context.config.buttons.category,
            title = context.translation.category.title,
            options = context.translation.buildCategoryOptions(component.model.value.query.category),
            click = { e ->
                playClick()
                component.onCategorySwitched(e.isRightClick)
            }
        )

    private val itemSlots: List<InventorySlot>
        get() = layout.mapSlotsNotNullIndexed(MenuSlotKey.CONTENT) { itemIndex, slotIndex ->
            component.model.value.items
                .getOrNull(itemIndex)
                ?.let { item -> buildItemSlot(item, slotIndex) }
        }

    private fun playClick() {
        context.soundPlayer.play(context.player, context.config.sounds.click)
    }

    private fun onPageClicked(offset: Int) {
        playClick()
        component.onPageSwitched(offset)
    }

    private fun onSearchClicked(e: InventoryClickEvent) {
        playClick()
        if (e.isRightClick) {
            component.onSearchChanged(null)
            return
        }
        router.navigate(GuiRouter.Route.SearchForm(context.player, route))
    }

    private fun choose(item: ItemKey) {
        val form = GuiRouter.Route.OrderForm(
            player = context.player,
            item = item,
            amount = "",
            reward = "",
            origin = route
        )
        router.navigate(form)
    }

    private fun buildItemSlot(item: CatalogItem, index: Int): InventorySlot {
        return context.button(
            index = index,
            item = item.key.toItemStack(),
            lines = listOf(resolveItemName(item.key, context.itemCatalog.findItem(item.key))),
            click = { choose(item.key) }
        )
    }

    override fun render() {
        super.render()
        setInventorySlot(borderButtons)
        setInventorySlot(itemSlots)
        setInventorySlot(searchButton)
        setInventorySlot(sortButton)
        setInventorySlot(categoryButton)
        setInventorySlot(backButton)
        val page = component.model.value.query.page
        if (page > 0) setInventorySlot(previousPageButton)
        if (page + 1 < component.model.value.pages) setInventorySlot(nextPageButton)
    }

    override fun onInventoryOpenEvent(e: InventoryOpenEvent) {
        context.soundPlayer.play(context.player, context.config.sounds.open)
        component.model
            .onEach { render() }
            .launchIn(menuScope)
    }

    override fun onInventoryClickEvent(e: InventoryClickEvent) {
        super.onInventoryClickEvent(e)
        e.isCancelled = true
        if (e.clickedInventory != e.view.bottomInventory) return
        val ownItem = e.currentItem?.takeIf { stack -> !stack.isEmpty } ?: return
        val item = ItemKey(ownItem.type.key.toString())
        if (component.isAllowed(item)) choose(item)
    }
}
