package ru.astrainteractive.astraorders.gui.bukkit.router

import io.papermc.paper.dialog.Dialog
import kotlinx.coroutines.launch
import org.bukkit.entity.Player
import org.bukkit.inventory.InventoryHolder
import ru.astrainteractive.astralibs.server.player.BukkitOnlineKPlayer
import ru.astrainteractive.astraorders.core.di.CoreModule
import ru.astrainteractive.astraorders.core.settings.model.PluginPermission
import ru.astrainteractive.astraorders.gui.api.action.api.SoundPlayer
import ru.astrainteractive.astraorders.gui.api.di.GuiModule
import ru.astrainteractive.astraorders.gui.api.router.api.GuiRouter
import ru.astrainteractive.astraorders.gui.bukkit.button.api.ButtonItemResolver
import ru.astrainteractive.astraorders.gui.bukkit.context.api.MenuContext
import ru.astrainteractive.astraorders.gui.bukkit.form.gui.FormDialogs
import ru.astrainteractive.astraorders.gui.bukkit.item.gui.ItemsMenu
import ru.astrainteractive.astraorders.gui.bukkit.order.gui.OrderMenu
import ru.astrainteractive.astraorders.gui.bukkit.order.gui.OrdersMenu
import ru.astrainteractive.astraorders.gui.bukkit.storage.gui.StorageMenu
import ru.astrainteractive.astraorders.order.api.di.OrderPlatformModule
import ru.astrainteractive.klibs.mikro.core.util.tryCast

internal class BukkitGuiRouter(
    private val coreModule: CoreModule,
    private val platformModule: OrderPlatformModule,
    private val guiModule: GuiModule,
    private val soundPlayer: SoundPlayer,
    private val buttonItemResolver: ButtonItemResolver
) : GuiRouter {
    private fun openMenu(player: Player, menu: InventoryHolder) {
        player.openInventory(menu.inventory)
    }

    private fun openDialog(player: Player, dialog: Dialog) {
        player.closeInventory()
        player.showDialog(dialog)
    }

    private fun buildDialogs(context: MenuContext): FormDialogs {
        return FormDialogs(
            context = context,
            component = guiModule.formComponent,
            router = this,
            scope = coreModule.ioScope
        )
    }

    private fun open(player: Player, route: GuiRouter.Route) {
        val context = MenuContext.Default(
            coreModule = coreModule,
            platformModule = platformModule,
            soundPlayer = soundPlayer,
            player = route.player
        )
        when (route) {
            is GuiRouter.Route.Orders -> {
                val menu = OrdersMenu(
                    context = context,
                    component = guiModule.buildOrdersComponent(route),
                    router = this,
                    buttonItemResolver = buttonItemResolver
                )
                openMenu(player, menu)
            }

            is GuiRouter.Route.Items -> {
                val menu = ItemsMenu(
                    context = context,
                    component = guiModule.buildItemsComponent(route),
                    router = this,
                    buttonItemResolver = buttonItemResolver
                )
                openMenu(player, menu)
            }

            is GuiRouter.Route.Storage -> {
                val menu = StorageMenu(
                    context = context,
                    component = guiModule.buildStorageComponent(route),
                    router = this,
                    buttonItemResolver = buttonItemResolver
                )
                openMenu(player, menu)
            }

            is GuiRouter.Route.Order -> {
                val menu = OrderMenu(
                    context = context,
                    route = route,
                    component = guiModule.buildOrderComponent(route),
                    router = this,
                    buttonItemResolver = buttonItemResolver
                )
                openMenu(player, menu)
            }

            is GuiRouter.Route.SearchForm -> openDialog(player, buildDialogs(context).buildSearch(route))
            is GuiRouter.Route.OrderForm -> openDialog(player, buildDialogs(context).buildOrder(route))
            is GuiRouter.Route.DeliveryForm -> openDialog(player, buildDialogs(context).buildDelivery(route))
            is GuiRouter.Route.CancellationForm -> openDialog(player, buildDialogs(context).buildCancellation(route))
        }
    }

    override fun navigate(route: GuiRouter.Route) {
        coreModule.mainScope.launch {
            val player = route.player.tryCast<BukkitOnlineKPlayer>()?.instance ?: return@launch
            if (!player.isOnline) return@launch
            val requiredPermission = when (route) {
                is GuiRouter.Route.Items, is GuiRouter.Route.OrderForm -> PluginPermission.Create
                else -> PluginPermission.Use
            }
            if (!route.player.hasPermission(requiredPermission)) {
                val translation = coreModule.pluginTranslationKrate.cachedValue
                route.player.sendMessage(translation.error.noPermission)
                return@launch
            }
            open(player, route)
        }
    }
}
