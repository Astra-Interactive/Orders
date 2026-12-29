package ru.astrainteractive.astraorders.gui.bukkit.storage.gui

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
import ru.astrainteractive.astraorders.data.dao.order.model.StoredItem
import ru.astrainteractive.astraorders.gui.api.order.util.buildOrdersQuery
import ru.astrainteractive.astraorders.gui.api.router.api.GuiRouter
import ru.astrainteractive.astraorders.gui.api.storage.component.StorageComponent
import ru.astrainteractive.astraorders.gui.bukkit.button.api.ButtonItemResolver
import ru.astrainteractive.astraorders.gui.bukkit.context.api.MenuContext
import ru.astrainteractive.astraorders.gui.bukkit.model.MenuSlotKey
import ru.astrainteractive.astraorders.gui.bukkit.slot.backButton
import ru.astrainteractive.astraorders.gui.bukkit.slot.borderButton
import ru.astrainteractive.astraorders.gui.bukkit.slot.button
import ru.astrainteractive.astraorders.gui.bukkit.slot.nextPageButton
import ru.astrainteractive.astraorders.gui.bukkit.slot.previousPageButton
import ru.astrainteractive.astraorders.gui.bukkit.util.toItemStack
import ru.astrainteractive.astraorders.gui.bukkit.util.toPagedLayout
import ru.astrainteractive.astraorders.order.api.util.resolveItemName
import ru.astrainteractive.klibs.mikro.core.coroutines.CoroutineFeature

internal class StorageMenu(
    private val context: MenuContext,
    private val component: StorageComponent,
    private val router: GuiRouter,
    private val buttonItemResolver: ButtonItemResolver
) : InventoryMenu() {
    private val layout = listOf(
        MenuSlotKey.PREVIOUS,
        MenuSlotKey.BORDER,
        MenuSlotKey.BORDER,
        MenuSlotKey.BORDER,
        MenuSlotKey.BACK,
        MenuSlotKey.BORDER,
        MenuSlotKey.BORDER,
        MenuSlotKey.BORDER,
        MenuSlotKey.NEXT
    ).toPagedLayout()

    override val menuScope: CoroutineScope = CoroutineFeature.Default(context.dispatchers.Main).withTimings()

    override val childComponents: List<CoroutineScope> = listOf(component)

    override val inventorySize: InventorySize = InventorySize.XL

    override val title: Component = context.render(context.translation.menu.storageTitle)

    private val borderButtons: List<InventorySlot>
        get() = layout.mapSlotsNotNull(MenuSlotKey.BORDER) { index ->
            context.borderButton(index = index, buttonItemResolver = buttonItemResolver)
        }

    private val backButton: InventorySlot
        get() = context.backButton(
            index = layout.firstIndexOf(MenuSlotKey.BACK),
            buttonItemResolver = buttonItemResolver,
            click = {
                val query = buildOrdersQuery(search = null, isOwn = true)
                router.navigate(GuiRouter.Route.Orders(context.player, query))
            }
        )

    private val previousPageButton: InventorySlot
        get() = context.previousPageButton(
            index = layout.firstIndexOf(MenuSlotKey.PREVIOUS),
            buttonItemResolver = buttonItemResolver,
            page = component.model.value.page - 1,
            pages = component.model.value.pages,
            click = { onPageClicked(-1) }
        )

    private val nextPageButton: InventorySlot
        get() = context.nextPageButton(
            index = layout.firstIndexOf(MenuSlotKey.NEXT),
            buttonItemResolver = buttonItemResolver,
            page = component.model.value.page + 1,
            pages = component.model.value.pages,
            click = { onPageClicked(1) }
        )

    private val storedItemSlots: List<InventorySlot>
        get() = layout.mapSlotsNotNullIndexed(MenuSlotKey.CONTENT) { itemIndex, slotIndex ->
            component.model.value.items
                .getOrNull(itemIndex)
                ?.let { storedItem -> buildStoredItemSlot(storedItem, slotIndex) }
        }

    private fun onPageClicked(offset: Int) {
        context.soundPlayer.play(context.player, context.config.sounds.click)
        component.onPageSwitched(offset)
    }

    private fun buildStoredItemSlot(storedItem: StoredItem, index: Int): InventorySlot {
        val info = context.translation.orderInfo
        return context.button(
            index = index,
            item = storedItem.item.toItemStack(),
            lines = listOf(
                resolveItemName(storedItem.item, context.itemCatalog.findItem(storedItem.item)),
                info.storedAmount.replace("%amount%", "${storedItem.amount}"),
                info.takeStack,
                info.takeAll
            ),
            click = { e -> component.onItemTaken(storedItem, e.isShiftClick) }
        )
    }

    override fun render() {
        super.render()
        setInventorySlot(borderButtons)
        setInventorySlot(storedItemSlots)
        setInventorySlot(backButton)
        val page = component.model.value.page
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
    }
}
