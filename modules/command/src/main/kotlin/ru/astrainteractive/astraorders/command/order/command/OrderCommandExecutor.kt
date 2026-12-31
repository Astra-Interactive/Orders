package ru.astrainteractive.astraorders.command.order.command

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import ru.astrainteractive.astralibs.localization.component.replace
import ru.astrainteractive.astralibs.server.player.OnlineKPlayer
import ru.astrainteractive.astraorders.core.settings.model.PluginTranslation
import ru.astrainteractive.astraorders.gui.api.action.component.PlayerActionComponent
import ru.astrainteractive.astraorders.gui.api.item.util.buildItemsQuery
import ru.astrainteractive.astraorders.gui.api.order.util.buildOrdersQuery
import ru.astrainteractive.astraorders.gui.api.router.api.GuiRouter
import ru.astrainteractive.astraorders.order.api.usecase.FindCustomerUseCase
import ru.astrainteractive.astraorders.order.api.util.toOrderMessage
import ru.astrainteractive.klibs.kstorage.api.CachedKrate
import ru.astrainteractive.klibs.kstorage.api.getValue

internal class OrderCommandExecutor(
    private val router: GuiRouter,
    private val playerActionComponent: PlayerActionComponent,
    private val adminActionExecutor: AdminActionExecutor,
    private val findCustomerUseCase: FindCustomerUseCase,
    private val ioScope: CoroutineScope,
    translationKrate: CachedKrate<PluginTranslation>
) {
    private val translation by translationKrate

    private suspend fun openCustomerOrders(player: OnlineKPlayer, customerName: String) {
        val customer = findCustomerUseCase.invoke(customerName).getOrElse { t ->
            player.sendMessage(t.toOrderMessage(translation))
            return
        }
        if (customer == null) {
            player.sendMessage(translation.error.unknownPlayer.replace("%player%", customerName))
            return
        }
        val query = buildOrdersQuery(search = null, isOwn = false).copy(customer = customer)
        router.navigate(GuiRouter.Route.Orders(player, query))
    }

    fun execute(command: OrderCommand) {
        when (command) {
            is OrderCommand.Browse -> {
                val query = buildOrdersQuery(search = command.search, isOwn = command.isOwn)
                router.navigate(GuiRouter.Route.Orders(command.player, query))
            }

            is OrderCommand.BrowseCustomer -> ioScope.launch {
                openCustomerOrders(command.player, command.customerName)
            }

            is OrderCommand.OpenStorage -> router.navigate(GuiRouter.Route.Storage(command.player))
            is OrderCommand.ChooseItem -> router.navigate(GuiRouter.Route.Items(command.player, buildItemsQuery()))
            is OrderCommand.Place -> ioScope.launch { playerActionComponent.place(command.player, command.draft) }
            is OrderCommand.ShowPending -> ioScope.launch { adminActionExecutor.showPending(command.sender) }
            is OrderCommand.Resolve -> ioScope.launch {
                adminActionExecutor.resolve(command.sender, command.resolution)
            }

            is OrderCommand.Close -> ioScope.launch { adminActionExecutor.close(command.sender, command.orderId) }
        }
    }
}
