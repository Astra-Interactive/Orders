package ru.astrainteractive.astraorders.order.api.util

import ru.astrainteractive.astralibs.localization.component.LocalizableComponent
import ru.astrainteractive.astralibs.localization.component.PlaceholderReplacement
import ru.astrainteractive.astralibs.localization.component.replace
import ru.astrainteractive.astralibs.localization.component.replaceAll
import ru.astrainteractive.astralibs.localization.duration.toLocalizableComponent
import ru.astrainteractive.astraorders.core.settings.model.PluginTranslation
import ru.astrainteractive.astraorders.data.dao.order.model.OrderStorageError
import ru.astrainteractive.astraorders.data.dao.order.util.toText
import ru.astrainteractive.astraorders.order.api.model.OrderRequestError

private fun resolveStorageErrorMessage(
    t: OrderStorageError,
    translation: PluginTranslation
): LocalizableComponent {
    val error = translation.error
    return when (t) {
        is OrderStorageError.QueryFailed -> error.unexpected
        is OrderStorageError.OrderNotActive -> error.orderNotActive
        is OrderStorageError.OrderFull -> error.orderFull
        is OrderStorageError.OwnOrder -> error.ownOrder
        is OrderStorageError.OrderBusy -> error.orderBusy
        is OrderStorageError.TooManyOrders -> error.tooManyOrders.replace("%limit%", "${t.limit}")
        is OrderStorageError.CooldownActive -> error.cooldown.replace(
            "%time%",
            t.left.toLocalizableComponent(translation.time)
        )
        is OrderStorageError.ServerPayoutLimitReached -> {
            error.serverPayoutLimit.replace("%limit%", t.limit.toText())
        }

        is OrderStorageError.NotEnoughStored -> error.notEnoughStored
        is OrderStorageError.OperationClosed -> error.operationClosed
    }
}

private fun resolveRequestErrorMessage(
    t: OrderRequestError,
    translation: PluginTranslation
): LocalizableComponent {
    val error = translation.error
    return when (t) {
        is OrderRequestError.ItemNotAllowed -> error.itemNotAllowed
        is OrderRequestError.AmountOutOfRange -> error.amountOutOfRange.replaceAll(
            PlaceholderReplacement.plain("%min%", "${t.min}"),
            PlaceholderReplacement.plain("%max%", "${t.max}")
        )

        is OrderRequestError.RewardOutOfRange -> error.rewardOutOfRange.replaceAll(
            PlaceholderReplacement.plain("%min%", t.min.toText()),
            PlaceholderReplacement.plain("%max%", t.max.toText())
        )

        is OrderRequestError.EconomyUnavailable -> error.economyUnavailable
        is OrderRequestError.EconomyFailed, is OrderRequestError.InventoryFailed -> error.unexpected
        is OrderRequestError.NotEnoughMoney -> error.notEnoughMoney.replace("%money%", t.money.toText())
        is OrderRequestError.NotEnoughItems -> error.notEnoughItems
        is OrderRequestError.NotOwner -> error.notOwner
        is OrderRequestError.PayoutFailed -> error.payoutFailed
        is OrderRequestError.OperationDisputed -> error.operationDisputed.replace("%id%", "${t.id.value}")
    }
}

fun Throwable.toOrderMessage(translation: PluginTranslation): LocalizableComponent {
    return when (this) {
        is OrderStorageError -> resolveStorageErrorMessage(this, translation)
        is OrderRequestError -> resolveRequestErrorMessage(this, translation)
        else -> translation.error.unexpected
    }
}
