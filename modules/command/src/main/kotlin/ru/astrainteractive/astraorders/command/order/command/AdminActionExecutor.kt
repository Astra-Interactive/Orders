package ru.astrainteractive.astraorders.command.order.command

import ru.astrainteractive.astralibs.command.api.brigadier.sender.KCommandSender
import ru.astrainteractive.astralibs.localization.component.LocalizableComponent
import ru.astrainteractive.astralibs.localization.component.PlaceholderReplacement
import ru.astrainteractive.astralibs.localization.component.replace
import ru.astrainteractive.astralibs.localization.component.replaceAll
import ru.astrainteractive.astralibs.server.bridge.PlatformServer
import ru.astrainteractive.astraorders.core.settings.model.PluginTranslation
import ru.astrainteractive.astraorders.data.dao.order.api.DisputedOperationRepository
import ru.astrainteractive.astraorders.data.dao.order.api.OrderRepository
import ru.astrainteractive.astraorders.data.dao.order.model.OrderCustomer
import ru.astrainteractive.astraorders.data.dao.order.model.OrderId
import ru.astrainteractive.astraorders.data.dao.order.model.OrderOperation
import ru.astrainteractive.astraorders.data.dao.order.model.OrderStatus
import ru.astrainteractive.astraorders.data.dao.order.util.toText
import ru.astrainteractive.astraorders.order.api.api.ItemCatalog
import ru.astrainteractive.astraorders.order.api.di.OrderModule
import ru.astrainteractive.astraorders.order.api.model.OperationResolution
import ru.astrainteractive.astraorders.order.api.util.resolveItemName
import ru.astrainteractive.astraorders.order.api.util.toOrderMessage
import ru.astrainteractive.klibs.kstorage.api.CachedKrate
import ru.astrainteractive.klibs.kstorage.api.getValue
import ru.astrainteractive.klibs.mikro.core.util.tryCast

internal class AdminActionExecutor(
    private val orderModule: OrderModule,
    private val orderRepository: OrderRepository,
    private val disputedOperationRepository: DisputedOperationRepository,
    private val itemCatalog: ItemCatalog,
    private val platformServer: PlatformServer,
    translationKrate: CachedKrate<PluginTranslation>
) {
    private val translation by translationKrate

    private fun toLine(operation: OrderOperation): LocalizableComponent {
        return translation.admin.pendingLine.replaceAll(
            PlaceholderReplacement.plain("%id%", "${operation.id.value}"),
            PlaceholderReplacement.plain("%kind%", operation.kind.name),
            PlaceholderReplacement.plain("%stage%", operation.stage.name),
            PlaceholderReplacement.plain("%order_id%", "${operation.orderId?.value ?: "-"}"),
            PlaceholderReplacement.plain("%player%", operation.player.name),
            PlaceholderReplacement("%item%", resolveItemName(operation.item, itemCatalog.findItem(operation.item))),
            PlaceholderReplacement.plain("%amount%", "${operation.itemAmount}"),
            PlaceholderReplacement.plain("%money%", operation.money.toText())
        )
    }

    private fun toPendingLines(operations: List<OrderOperation>): List<LocalizableComponent> {
        if (operations.isEmpty()) return listOf(translation.admin.pendingEmpty)
        val title = translation.admin.pendingTitle.replace("%amount%", "${operations.size}")
        return listOf(title) + operations.map(::toLine)
    }

    private suspend fun tellCustomer(orderId: OrderId, message: LocalizableComponent) {
        val order = orderRepository.loadOrder(orderId).getOrNull() ?: return
        val customer = order.customer.tryCast<OrderCustomer.Player>()?.player ?: return
        platformServer.findOnlinePlayer(customer.uuid)?.sendMessage(message)
    }

    suspend fun showPending(sender: KCommandSender) {
        val lines = disputedOperationRepository.loadDisputed().fold(
            onSuccess = ::toPendingLines,
            onFailure = { t -> listOf(t.toOrderMessage(translation)) }
        )
        lines.forEach(sender::sendMessage)
    }

    suspend fun resolve(sender: KCommandSender, resolution: OperationResolution) {
        val message = orderModule.resolveOperationUseCase.invoke(resolution).fold(
            onSuccess = { operation -> translation.admin.resolved.replace("%id%", "${operation.id.value}") },
            onFailure = { t -> t.toOrderMessage(translation) }
        )
        sender.sendMessage(message)
    }

    suspend fun close(sender: KCommandSender, orderId: OrderId) {
        val refund = orderModule.closeOrderUseCase.invoke(
            orderId = orderId,
            closedStatus = OrderStatus.CANCELLED,
            requester = null
        ).getOrElse { t ->
            sender.sendMessage(t.toOrderMessage(translation))
            return
        }
        val message = translation.notice.cancelled.replaceAll(
            PlaceholderReplacement.plain("%order_id%", "${orderId.value}"),
            PlaceholderReplacement.plain("%money%", refund.toText())
        )
        sender.sendMessage(message)
        tellCustomer(orderId, message)
    }
}
