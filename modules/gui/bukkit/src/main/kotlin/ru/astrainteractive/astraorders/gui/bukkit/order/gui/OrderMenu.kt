package ru.astrainteractive.astraorders.gui.bukkit.order.gui

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import net.kyori.adventure.text.Component
import org.bukkit.event.inventory.InventoryClickEvent
import org.bukkit.event.inventory.InventoryOpenEvent
import ru.astrainteractive.astralibs.coroutines.withTimings
import ru.astrainteractive.astralibs.localization.component.LocalizableComponent
import ru.astrainteractive.astralibs.localization.component.PlaceholderReplacement
import ru.astrainteractive.astralibs.localization.component.replace
import ru.astrainteractive.astralibs.localization.component.replaceAll
import ru.astrainteractive.astralibs.menu.clicker.Click
import ru.astrainteractive.astralibs.menu.core.setInventorySlot
import ru.astrainteractive.astralibs.menu.inventory.api.InventoryMenu
import ru.astrainteractive.astralibs.menu.inventory.model.InventorySize
import ru.astrainteractive.astralibs.menu.slot.InventorySlot
import ru.astrainteractive.astraorders.data.dao.order.model.Order
import ru.astrainteractive.astraorders.data.dao.order.util.computePayout
import ru.astrainteractive.astraorders.data.dao.order.util.computeRefund
import ru.astrainteractive.astraorders.data.dao.order.util.computeRemainingAmount
import ru.astrainteractive.astraorders.data.dao.order.util.isOpenAt
import ru.astrainteractive.astraorders.data.dao.order.util.toText
import ru.astrainteractive.astraorders.gui.api.order.component.OrderComponent
import ru.astrainteractive.astraorders.gui.api.router.api.GuiRouter
import ru.astrainteractive.astraorders.gui.bukkit.context.api.MenuContext
import ru.astrainteractive.astraorders.gui.bukkit.model.MenuSlotKey
import ru.astrainteractive.astraorders.gui.bukkit.order.util.createOrderLore
import ru.astrainteractive.astraorders.gui.bukkit.slot.backButton
import ru.astrainteractive.astraorders.gui.bukkit.slot.borderButton
import ru.astrainteractive.astraorders.gui.bukkit.slot.button
import ru.astrainteractive.astraorders.gui.bukkit.util.orderLayout
import ru.astrainteractive.astraorders.gui.bukkit.util.toItemStack
import ru.astrainteractive.astraorders.order.api.util.toDisplayName
import ru.astrainteractive.klibs.mikro.core.coroutines.CoroutineFeature

internal class OrderMenu(
    private val context: MenuContext,
    private val route: GuiRouter.Route.Order,
    private val component: OrderComponent,
    private val router: GuiRouter
) : InventoryMenu() {
    private val layout = orderLayout()

    override val menuScope: CoroutineScope = CoroutineFeature
        .Default(context.dispatchers.Main)
        .withTimings()

    override val childComponents: List<CoroutineScope> = listOf(component)

    override val inventorySize: InventorySize = InventorySize.S

    override val title: Component = context.render(
        context.translation.menu.orderTitle.replace("%order_id%", "${route.orderId.value}")
    )

    private val borderButtons: List<InventorySlot>
        get() = layout.mapSlotsNotNull(MenuSlotKey.BORDER, context::borderButton)

    private val backButton: InventorySlot
        get() = context.backButton(
            index = layout.firstIndexOf(MenuSlotKey.BACK),
            click = { router.navigate(route.origin) }
        )

    private val deliverAmountButton: InventorySlot
        get() = context.button(
            index = layout.firstIndexOf(MenuSlotKey.DELIVER_AMOUNT),
            item = context.config.buttons.deliverAmount.toItemStack(),
            lines = listOf(context.translation.orderInfo.deliverAmount),
            click = { router.navigate(GuiRouter.Route.DeliveryForm(context.player, route)) }
        )

    private fun createDeliveryLine(order: Order, amount: Int): LocalizableComponent {
        val info = context.translation.orderInfo
        if (amount <= 0) return info.deliverNothing
        return info.deliverPay.replaceAll(
            PlaceholderReplacement.plain("%amount%", "$amount"),
            PlaceholderReplacement.plain("%money%", order.computePayout(amount).toText())
        )
    }

    private fun createDeliverStackSlot(state: OrderComponent.Model): InventorySlot {
        val order = state.order
        val stackSize = context.itemCatalog.findItem(order.item)?.maxStackSize ?: 1
        val amount = state.ownedAmount
            .coerceAtMost(order.computeRemainingAmount())
            .coerceAtMost(stackSize)
        return context.button(
            index = layout.firstIndexOf(MenuSlotKey.DELIVER_STACK),
            item = context.config.buttons.deliverStack.toItemStack(),
            lines = listOf(context.translation.orderInfo.deliverStack, createDeliveryLine(order, amount)),
            click = { component.onDelivered(amount) }
        )
    }

    private fun createDeliverAllSlot(state: OrderComponent.Model): InventorySlot {
        val order = state.order
        val amount = state.ownedAmount.coerceAtMost(order.computeRemainingAmount())
        return context.button(
            index = layout.firstIndexOf(MenuSlotKey.DELIVER_ALL),
            item = context.config.buttons.deliverAll.toItemStack(),
            lines = listOf(context.translation.orderInfo.deliverAll, createDeliveryLine(order, amount)),
            click = { component.onDelivered(amount) }
        )
    }

    private fun createCancelSlot(order: Order): InventorySlot {
        val info = context.translation.orderInfo
        return context.button(
            index = layout.firstIndexOf(MenuSlotKey.CANCEL),
            item = context.config.buttons.cancel.toItemStack(),
            lines = listOf(info.cancel, info.cancelRefund.replace("%money%", order.computeRefund().toText())),
            click = { router.navigate(GuiRouter.Route.CancellationForm(context.player, route)) }
        )
    }

    private fun createOrderSlot(order: Order): InventorySlot {
        val name = context.itemCatalog.toDisplayName(order.item)
        return context.button(
            index = layout.firstIndexOf(MenuSlotKey.ORDER),
            item = order.item.toItemStack(),
            lines = listOf(name) + context.createOrderLore(order),
            click = Click.Empty
        )
    }

    override fun render() {
        super.render()
        val state = component.model.value ?: return
        setInventorySlot(borderButtons)
        setInventorySlot(backButton)
        setInventorySlot(createOrderSlot(state.order))
        if (!state.order.isOpenAt(context.clock.now())) return
        if (state.isOwner) {
            setInventorySlot(createCancelSlot(state.order))
            return
        }
        setInventorySlot(createDeliverStackSlot(state))
        setInventorySlot(deliverAmountButton)
        setInventorySlot(createDeliverAllSlot(state))
    }

    override fun onInventoryOpenEvent(e: InventoryOpenEvent) {
        context.soundPlayer.play(context.player, context.config.sounds.open)
        component.model.filterNotNull()
            .onEach { render() }
            .launchIn(menuScope)
    }

    override fun onInventoryClickEvent(e: InventoryClickEvent) {
        super.onInventoryClickEvent(e)
        e.isCancelled = true
    }
}
