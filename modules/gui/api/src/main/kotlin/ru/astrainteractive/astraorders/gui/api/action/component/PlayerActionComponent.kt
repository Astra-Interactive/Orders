package ru.astrainteractive.astraorders.gui.api.action.component

import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.withContext
import ru.astrainteractive.astralibs.localization.component.LocalizableComponent
import ru.astrainteractive.astralibs.localization.component.PlaceholderReplacement
import ru.astrainteractive.astralibs.localization.component.replaceAll
import ru.astrainteractive.astralibs.server.player.OnlineKPlayer
import ru.astrainteractive.astraorders.core.settings.model.PluginConfig
import ru.astrainteractive.astraorders.core.settings.model.PluginPermission
import ru.astrainteractive.astraorders.core.settings.model.PluginTranslation
import ru.astrainteractive.astraorders.data.dao.order.model.OrderId
import ru.astrainteractive.astraorders.data.dao.order.model.OrderStatus
import ru.astrainteractive.astraorders.data.dao.order.model.StoredItem
import ru.astrainteractive.astraorders.data.dao.order.util.toText
import ru.astrainteractive.astraorders.gui.api.action.api.SoundPlayer
import ru.astrainteractive.astraorders.order.api.api.ItemCatalog
import ru.astrainteractive.astraorders.order.api.di.OrderModule
import ru.astrainteractive.astraorders.order.api.model.OrderDraft
import ru.astrainteractive.astraorders.order.api.util.buildOrderReplacements
import ru.astrainteractive.astraorders.order.api.util.resolveItemName
import ru.astrainteractive.astraorders.order.api.util.toOrderMessage
import ru.astrainteractive.astraorders.order.api.util.toOrderPlayer
import ru.astrainteractive.klibs.kstorage.api.CachedKrate
import ru.astrainteractive.klibs.kstorage.api.getValue

class PlayerActionComponent(
    private val orderModule: OrderModule,
    private val itemCatalog: ItemCatalog,
    private val soundPlayer: SoundPlayer,
    configKrate: CachedKrate<PluginConfig>,
    translationKrate: CachedKrate<PluginTranslation>
) {
    private val config by configKrate
    private val translation by translationKrate

    private fun report(
        player: OnlineKPlayer,
        message: LocalizableComponent,
        isSuccess: Boolean
    ): Boolean {
        player.sendMessage(message)
        soundPlayer.play(player, if (isSuccess) config.sounds.success else config.sounds.fail)
        return isSuccess
    }

    private suspend fun <T> perform(
        player: OnlineKPlayer,
        permission: PluginPermission,
        action: suspend () -> Result<T>,
        message: (T) -> LocalizableComponent
    ): Boolean {
        if (!player.hasPermission(permission)) {
            return report(
                player = player,
                message = translation.error.noPermission,
                isSuccess = false
            )
        }
        return withContext(NonCancellable) {
            val result = action.invoke()
            report(
                player = player,
                message = result.fold(onSuccess = message::invoke, onFailure = { t -> t.toOrderMessage(translation) }),
                isSuccess = result.isSuccess
            )
        }
    }

    fun notifyInvalidNumber(player: OnlineKPlayer) {
        player.sendMessage(translation.error.invalidNumber)
    }

    suspend fun place(player: OnlineKPlayer, draft: OrderDraft): Boolean {
        return perform(
            player = player,
            permission = PluginPermission.Create,
            action = { orderModule.placeOrderUseCase.invoke(player, draft) },
            message = { order ->
                val replacements = buildOrderReplacements(
                    order = order,
                    itemName = resolveItemName(order.item, itemCatalog.findItem(order.item)),
                    translation = translation
                )
                translation.notice.placed.replaceAll(replacements)
            }
        )
    }

    suspend fun deliver(
        player: OnlineKPlayer,
        orderId: OrderId,
        amount: Int
    ): Boolean {
        return perform(
            player = player,
            permission = PluginPermission.Deliver,
            action = {
                orderModule.deliverItemsUseCase.invoke(
                    performer = player,
                    orderId = orderId,
                    wantedAmount = amount
                )
            },
            message = { operation ->
                val itemName = resolveItemName(operation.item, itemCatalog.findItem(operation.item))
                translation.notice.delivered.replaceAll(
                    PlaceholderReplacement("%item%", itemName),
                    PlaceholderReplacement.plain("%amount%", "${operation.itemAmount}"),
                    PlaceholderReplacement.plain("%money%", operation.money.toText())
                )
            }
        )
    }

    suspend fun cancel(player: OnlineKPlayer, orderId: OrderId): Boolean {
        return perform(
            player = player,
            permission = PluginPermission.Use,
            action = {
                orderModule.closeOrderUseCase.invoke(
                    orderId = orderId,
                    closedStatus = OrderStatus.CANCELLED,
                    requester = player.toOrderPlayer()
                )
            },
            message = { money ->
                translation.notice.cancelled.replaceAll(
                    PlaceholderReplacement.plain("%order_id%", "${orderId.value}"),
                    PlaceholderReplacement.plain("%money%", money.toText())
                )
            }
        )
    }

    suspend fun collect(player: OnlineKPlayer, storedItem: StoredItem): Boolean {
        return perform(
            player = player,
            permission = PluginPermission.Use,
            action = { orderModule.collectItemsUseCase.invoke(player, storedItem) },
            message = { amount ->
                if (amount == 0) return@perform translation.error.inventoryFull
                val itemName = resolveItemName(storedItem.item, itemCatalog.findItem(storedItem.item))
                translation.notice.collected.replaceAll(
                    PlaceholderReplacement("%item%", itemName),
                    PlaceholderReplacement.plain("%amount%", "$amount")
                )
            }
        )
    }
}
