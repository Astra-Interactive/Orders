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
import ru.astrainteractive.astraorders.gui.bukkit.button.api.ButtonItemResolver
import ru.astrainteractive.astraorders.gui.bukkit.context.api.MenuContext
import ru.astrainteractive.astraorders.gui.bukkit.model.MenuSlotKey
import ru.astrainteractive.astraorders.gui.bukkit.order.util.buildOrderLore
import ru.astrainteractive.astraorders.gui.bukkit.slot.backButton
import ru.astrainteractive.astraorders.gui.bukkit.slot.borderButton
import ru.astrainteractive.astraorders.gui.bukkit.slot.button
import ru.astrainteractive.astraorders.gui.bukkit.util.orderLayout
import ru.astrainteractive.astraorders.gui.bukkit.util.toItemStack
import ru.astrainteractive.astraorders.order.api.util.resolveItemName
import ru.astrainteractive.klibs.mikro.core.coroutines.CoroutineFeature

internal class OrderMenu(
    private val context: MenuContext,
    private val route: GuiRouter.Route.Order,
    private val component: OrderComponent,
    private val router: GuiRouter,
    private val buttonItemResolver: ButtonItemResolver
) : InventoryMenu() {
    private val layout = orderLayout()

    override val menuScope: CoroutineScope = CoroutineFeature.Default(context.dispatchers.Main).withTimings()

    override val childComponents: List<CoroutineScope> = listOf(component)

    override val inventorySize: InventorySize = InventorySize.S

    override val title: Component = context.render(
        context.translation.menu.orderTitle.replace("%order_id%", "${route.orderId.value}")
    )

    private val borderButtons: List<InventorySlot>
        get() = layout.mapSlotsNotNull(MenuSlotKey.BORDER) { index ->
            context.borderButton(index = index, buttonItemResolver = buttonItemResolver)
        }

    private val backButton: InventorySlot
        get() = context.backButton(
            index = layout.firstIndexOf(MenuSlotKey.BACK),
            buttonItemResolver = buttonItemResolver,
            click = { router.navigate(route.origin) }
        )

    private val deliverAmountButton: InventorySlot
        get() = context.button(
            index = layout.firstIndexOf(MenuSlotKey.DELIVER_AMOUNT),
            item = buttonItemResolver.resolve(context.config.buttons.deliverAmount),
            lines = listOf(context.translation.orderInfo.deliverAmount),
            click = { router.navigate(GuiRouter.Route.DeliveryForm(context.player, route)) }
        )

    private fun buildDeliveryLine(order: Order, amount: Int): LocalizableComponent {
        val info = context.translation.orderInfo
        if (amount <= 0) return info.deliverNothing
        return info.deliverPay.replaceAll(
            PlaceholderReplacement.plain("%amount%", "$amount"),
            PlaceholderReplacement.plain("%money%", order.computePayout(amount).toText())
        )
    }

    override fun render() {
        super.render()
        val state = component.model.value ?: return
        val order = state.order
        val itemName = resolveItemName(order.item, context.itemCatalog.findItem(order.item))
        val orderLore = buildOrderLore(
            order = order,
            translation = context.translation,
            now = context.clock.now()
        )
        setInventorySlot(borderButtons)
        setInventorySlot(backButton)
        setInventorySlot(
            context.button(
                index = layout.firstIndexOf(MenuSlotKey.ORDER),
                item = order.item.toItemStack(),
                lines = listOf(itemName) + orderLore,
                click = Click.Empty
            )
        )
        if (!order.isOpenAt(context.clock.now())) return
        if (state.isOwner) {
            val info = context.translation.orderInfo
            val refund = order.computeRefund().toText()
            setInventorySlot(
                context.button(
                    index = layout.firstIndexOf(MenuSlotKey.CANCEL),
                    item = buttonItemResolver.resolve(context.config.buttons.cancel),
                    lines = listOf(info.cancel, info.cancelRefund.replace("%money%", refund)),
                    click = { router.navigate(GuiRouter.Route.CancellationForm(context.player, route)) }
                )
            )
            return
        }
        val stackSize = context.itemCatalog.findItem(order.item)?.maxStackSize ?: 1
        val stackAmount = state.ownedAmount.coerceAtMost(order.computeRemainingAmount()).coerceAtMost(stackSize)
        setInventorySlot(
            context.button(
                index = layout.firstIndexOf(MenuSlotKey.DELIVER_STACK),
                item = buttonItemResolver.resolve(context.config.buttons.deliverStack),
                lines = listOf(context.translation.orderInfo.deliverStack, buildDeliveryLine(order, stackAmount)),
                click = { component.onDelivered(stackAmount) }
            )
        )
        setInventorySlot(deliverAmountButton)
        val allAmount = state.ownedAmount.coerceAtMost(order.computeRemainingAmount())
        setInventorySlot(
            context.button(
                index = layout.firstIndexOf(MenuSlotKey.DELIVER_ALL),
                item = buttonItemResolver.resolve(context.config.buttons.deliverAll),
                lines = listOf(context.translation.orderInfo.deliverAll, buildDeliveryLine(order, allAmount)),
                click = { component.onDelivered(allAmount) }
            )
        )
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
