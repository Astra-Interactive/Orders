package ru.astrainteractive.astraorders.command.order.command

import ru.astrainteractive.astralibs.command.api.brigadier.sender.KCommandSender
import ru.astrainteractive.astralibs.server.player.OnlineKPlayer
import ru.astrainteractive.astraorders.data.dao.order.model.OrderId
import ru.astrainteractive.astraorders.order.api.model.OperationResolution
import ru.astrainteractive.astraorders.order.api.model.OrderDraft

internal sealed interface OrderCommand {
    class Browse(
        val player: OnlineKPlayer,
        val search: String?,
        val isOwn: Boolean
    ) : OrderCommand

    class BrowseCustomer(val player: OnlineKPlayer, val customerName: String) : OrderCommand

    class OpenStorage(val player: OnlineKPlayer) : OrderCommand

    class ChooseItem(val player: OnlineKPlayer) : OrderCommand

    class Place(val player: OnlineKPlayer, val draft: OrderDraft) : OrderCommand

    class ShowPending(val sender: KCommandSender) : OrderCommand

    class Resolve(val sender: KCommandSender, val resolution: OperationResolution) : OrderCommand

    class Close(val sender: KCommandSender, val orderId: OrderId) : OrderCommand
}
