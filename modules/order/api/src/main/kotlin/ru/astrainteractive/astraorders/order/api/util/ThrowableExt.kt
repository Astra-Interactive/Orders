package ru.astrainteractive.astraorders.order.api.util

import ru.astrainteractive.astralibs.localization.component.LocalizableComponent
import ru.astrainteractive.astralibs.localization.component.PlaceholderReplacement
import ru.astrainteractive.astralibs.localization.component.replace
import ru.astrainteractive.astralibs.localization.component.replaceAll
import ru.astrainteractive.astraorders.core.settings.model.PluginTranslation
import ru.astrainteractive.astraorders.data.dao.order.model.OrderStorageError
import ru.astrainteractive.astraorders.data.dao.order.util.toText
import ru.astrainteractive.astraorders.order.api.model.OrderRequestError

private fun OrderStorageError.toMessage(translation: PluginTranslation): LocalizableComponent {
    val error = translation.error
    return when (this) {
        is OrderStorageError.QueryFailed -> error.unexpected
        is OrderStorageError.OrderNotActive -> error.orderNotActive
        is OrderStorageError.OrderFull -> error.orderFull
        is OrderStorageError.OwnOrder -> error.ownOrder
        is OrderStorageError.OrderBusy -> error.orderBusy
        is OrderStorageError.TooManyOrders -> error.tooManyOrders.replace("%limit%", "$limit")
        is OrderStorageError.CooldownActive -> error.cooldown.replace("%time%", left.toText(translation.time))
        is OrderStorageError.ServerPayoutLimitReached -> error.serverPayoutLimit.replace("%limit%", limit.toText())
        is OrderStorageError.NotEnoughStored -> error.notEnoughStored
        is OrderStorageError.OperationClosed -> error.operationClosed
    }
}

private fun OrderRequestError.toMessage(translation: PluginTranslation): LocalizableComponent {
    val error = translation.error
    return when (this) {
        is OrderRequestError.ItemNotAllowed -> error.itemNotAllowed
        is OrderRequestError.AmountOutOfRange -> error.amountOutOfRange.replaceAll(
            PlaceholderReplacement.plain("%min%", "$min"),
            PlaceholderReplacement.plain("%max%", "$max")
        )

        is OrderRequestError.RewardOutOfRange -> error.rewardOutOfRange.replaceAll(
            PlaceholderReplacement.plain("%min%", min.toText()),
            PlaceholderReplacement.plain("%max%", max.toText())
        )

        is OrderRequestError.EconomyUnavailable -> error.economyUnavailable
        is OrderRequestError.EconomyFailed, is OrderRequestError.InventoryFailed -> error.unexpected
        is OrderRequestError.NotEnoughMoney -> error.notEnoughMoney.replace("%money%", money.toText())
        is OrderRequestError.NotEnoughItems -> error.notEnoughItems
        is OrderRequestError.NotOwner -> error.notOwner
        is OrderRequestError.PayoutFailed -> error.payoutFailed
        is OrderRequestError.OperationDisputed -> error.operationDisputed.replace("%id%", "${id.value}")
    }
}

fun Throwable.toOrderMessage(translation: PluginTranslation): LocalizableComponent {
    return when (this) {
        is OrderStorageError -> toMessage(translation)
        is OrderRequestError -> toMessage(translation)
        else -> translation.error.unexpected
    }
}
