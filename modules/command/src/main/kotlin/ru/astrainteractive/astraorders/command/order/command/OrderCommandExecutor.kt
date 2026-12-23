package ru.astrainteractive.astraorders.command.order.command

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import ru.astrainteractive.astraorders.gui.api.action.component.PlayerActionComponent
import ru.astrainteractive.astraorders.gui.api.item.util.createItemsQuery
import ru.astrainteractive.astraorders.gui.api.order.util.createOrdersQuery
import ru.astrainteractive.astraorders.gui.api.router.api.GuiRouter

internal class OrderCommandExecutor(
    private val router: GuiRouter,
    private val playerActionComponent: PlayerActionComponent,
    private val adminActionExecutor: AdminActionExecutor,
    private val ioScope: CoroutineScope
) {
    fun execute(command: OrderCommand) {
        when (command) {
            is OrderCommand.Browse -> {
                val query = createOrdersQuery(search = command.search, isOwn = command.isOwn)
                router.navigate(GuiRouter.Route.Orders(command.player, query))
            }

            is OrderCommand.OpenStorage -> router.navigate(GuiRouter.Route.Storage(command.player))
            is OrderCommand.ChooseItem -> router.navigate(GuiRouter.Route.Items(command.player, createItemsQuery()))
            is OrderCommand.Place -> ioScope.launch { playerActionComponent.place(command.player, command.draft) }
            is OrderCommand.ShowPending -> ioScope.launch { adminActionExecutor.showPending(command.sender) }
            is OrderCommand.Resolve -> ioScope.launch {
                adminActionExecutor.resolve(command.sender, command.resolution)
            }

            is OrderCommand.Close -> ioScope.launch { adminActionExecutor.close(command.sender, command.orderId) }
        }
    }
}
