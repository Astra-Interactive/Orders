package ru.astrainteractive.astraorders.gui.bukkit.order.gui

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import net.kyori.adventure.text.Component
import org.bukkit.event.inventory.InventoryClickEvent
import org.bukkit.event.inventory.InventoryOpenEvent
import ru.astrainteractive.astralibs.coroutines.withTimings
import ru.astrainteractive.astralibs.localization.component.replace
import ru.astrainteractive.astralibs.menu.core.setInventorySlot
import ru.astrainteractive.astralibs.menu.inventory.api.InventoryMenu
import ru.astrainteractive.astralibs.menu.inventory.model.InventorySize
import ru.astrainteractive.astralibs.menu.layout.mapSlotsNotNullIndexed
import ru.astrainteractive.astralibs.menu.slot.InventorySlot
import ru.astrainteractive.astraorders.data.dao.order.model.Order
import ru.astrainteractive.astraorders.gui.api.item.util.buildItemsQuery
import ru.astrainteractive.astraorders.gui.api.order.component.OrdersComponent
import ru.astrainteractive.astraorders.gui.api.order.util.buildOrdersQuery
import ru.astrainteractive.astraorders.gui.api.router.api.GuiRouter
import ru.astrainteractive.astraorders.gui.bukkit.button.api.ButtonItemResolver
import ru.astrainteractive.astraorders.gui.bukkit.context.api.MenuContext
import ru.astrainteractive.astraorders.gui.bukkit.model.MenuSlotKey
import ru.astrainteractive.astraorders.gui.bukkit.order.util.buildOrderLore
import ru.astrainteractive.astraorders.gui.bukkit.slot.button
import ru.astrainteractive.astraorders.gui.bukkit.slot.nextPageButton
import ru.astrainteractive.astraorders.gui.bukkit.slot.optionButton
import ru.astrainteractive.astraorders.gui.bukkit.slot.previousPageButton
import ru.astrainteractive.astraorders.gui.bukkit.slot.searchButton
import ru.astrainteractive.astraorders.gui.bukkit.util.buildCategoryOptions
import ru.astrainteractive.astraorders.gui.bukkit.util.buildSortOptions
import ru.astrainteractive.astraorders.gui.bukkit.util.toItemStack
import ru.astrainteractive.astraorders.gui.bukkit.util.toPagedLayout
import ru.astrainteractive.astraorders.order.api.util.resolveItemName
import ru.astrainteractive.klibs.mikro.core.coroutines.CoroutineFeature

internal class OrdersMenu(
    private val context: MenuContext,
    private val component: OrdersComponent,
    private val router: GuiRouter,
    private val buttonItemResolver: ButtonItemResolver
) : InventoryMenu() {
    private val layout = listOf(
        MenuSlotKey.PREVIOUS,
        MenuSlotKey.SEARCH,
        MenuSlotKey.SORT,
        MenuSlotKey.CATEGORY,
        MenuSlotKey.CREATE,
        MenuSlotKey.MY_ORDERS,
        MenuSlotKey.STORAGE,
        MenuSlotKey.REFRESH,
        MenuSlotKey.NEXT
    ).toPagedLayout()

    override val menuScope: CoroutineScope = CoroutineFeature.Default(context.dispatchers.Main).withTimings()

    override val childComponents: List<CoroutineScope> = listOf(component)

    override val inventorySize: InventorySize = InventorySize.XL

    override val title: Component = context.render(
        with(context.translation.menu) {
            val query = component.model.value.query
            query.customer
                ?.let { customer -> playerOrdersTitle.replace("%player%", customer.name) }
                ?: if (query.isOwn) myOrdersTitle else ordersTitle
        }
    )

    private val route: GuiRouter.Route.Orders
        get() = GuiRouter.Route.Orders(context.player, component.model.value.query)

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
            hint = context.translation.menu.searchHint,
            search = component.model.value.query.search,
            click = ::onSearchClicked
        )

    private val sortButton: InventorySlot
        get() = context.optionButton(
            index = layout.firstIndexOf(MenuSlotKey.SORT),
            buttonItemResolver = buttonItemResolver,
            view = context.config.buttons.sort,
            title = context.translation.sort.title,
            options = context.translation.buildSortOptions(component.model.value.query.sort),
            click = { e ->
                playClick()
                component.onSortSwitched(e.isRightClick)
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

    private val createButton: InventorySlot
        get() = context.button(
            index = layout.firstIndexOf(MenuSlotKey.CREATE),
            item = buttonItemResolver.resolve(context.config.buttons.create),
            lines = listOf(context.translation.menu.create, context.translation.menu.createHint),
            click = { router.navigate(GuiRouter.Route.Items(context.player, buildItemsQuery())) }
        )

    private val allOrdersButton: InventorySlot
        get() = context.button(
            index = layout.firstIndexOf(MenuSlotKey.MY_ORDERS),
            item = buttonItemResolver.resolve(context.config.buttons.back),
            lines = listOf(context.translation.menu.back),
            click = {
                val query = buildOrdersQuery(search = null, isOwn = false)
                router.navigate(GuiRouter.Route.Orders(context.player, query))
            }
        )

    private val myOrdersButton: InventorySlot
        get() = context.button(
            index = layout.firstIndexOf(MenuSlotKey.MY_ORDERS),
            item = buttonItemResolver.resolve(context.config.buttons.myOrders),
            lines = listOf(context.translation.menu.myOrders),
            click = {
                val query = buildOrdersQuery(search = null, isOwn = true)
                router.navigate(GuiRouter.Route.Orders(context.player, query))
            }
        )

    private val storageButton: InventorySlot
        get() = context.button(
            index = layout.firstIndexOf(MenuSlotKey.STORAGE),
            item = buttonItemResolver.resolve(context.config.buttons.storage),
            lines = listOf(context.translation.menu.storage, context.translation.menu.storageHint),
            click = { router.navigate(GuiRouter.Route.Storage(context.player)) }
        )

    private val refreshButton: InventorySlot
        get() = context.button(
            index = layout.firstIndexOf(MenuSlotKey.REFRESH),
            item = buttonItemResolver.resolve(context.config.buttons.refresh),
            lines = listOf(context.translation.menu.refresh),
            click = {
                playClick()
                component.onRefreshed()
            }
        )

    private val orderSlots: List<InventorySlot>
        get() = layout.mapSlotsNotNullIndexed(MenuSlotKey.CONTENT) { orderIndex, slotIndex ->
            component.model.value.orders
                .getOrNull(orderIndex)
                ?.let { order -> buildOrderSlot(order, slotIndex) }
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

    private fun buildOrderSlot(order: Order, index: Int): InventorySlot {
        val name = resolveItemName(order.item, context.itemCatalog.findItem(order.item))
        val orderLore = buildOrderLore(
            order = order,
            translation = context.translation,
            now = context.clock.now()
        )
        return context.button(
            index = index,
            item = order.item.toItemStack(),
            lines = listOf(name) + orderLore + context.translation.orderInfo.openHint,
            click = {
                val orderRoute = GuiRouter.Route.Order(
                    player = context.player,
                    orderId = order.id,
                    origin = route
                )
                router.navigate(orderRoute)
            }
        )
    }

    override fun render() {
        super.render()
        setInventorySlot(orderSlots)
        setInventorySlot(searchButton)
        setInventorySlot(sortButton)
        setInventorySlot(categoryButton)
        setInventorySlot(createButton)
        setInventorySlot(if (component.model.value.query.isOwn) allOrdersButton else myOrdersButton)
        setInventorySlot(storageButton)
        setInventorySlot(refreshButton)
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
        playClick()
        component.onSearchChanged(ownItem.type.key.toString())
    }
}
