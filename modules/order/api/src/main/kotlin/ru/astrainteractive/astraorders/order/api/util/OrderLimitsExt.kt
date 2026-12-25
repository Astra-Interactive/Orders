package ru.astrainteractive.astraorders.order.api.util

import ru.astrainteractive.astraorders.core.settings.model.PluginConfig
import ru.astrainteractive.astraorders.data.dao.order.model.ItemKey
import ru.astrainteractive.astraorders.data.dao.order.model.Money
import ru.astrainteractive.astraorders.data.dao.order.util.toMoney
import ru.astrainteractive.astraorders.order.api.model.OrderDraft
import ru.astrainteractive.astraorders.order.api.model.OrderRequestError

private fun String.toItemPattern(): Regex {
    return split('*')
        .joinToString(separator = ".*", transform = Regex::escape)
        .toRegex()
}

fun PluginConfig.OrderLimits.isItemAllowed(item: ItemKey): Boolean {
    return itemBlacklist.none { pattern -> pattern.toItemPattern().matches(item.value) }
}

fun PluginConfig.OrderLimits.computeCommission(reward: Money): Money {
    val percentScale = 2
    return reward.cents.toBigDecimal()
        .movePointLeft(Money.SCALE)
        .multiply(commissionPercent.toBigDecimal())
        .movePointLeft(percentScale)
        .toMoney()
}

fun PluginConfig.OrderLimits.findDraftError(draft: OrderDraft): OrderRequestError? {
    val minMoney = minReward.toMoney()
    val maxMoney = maxReward.toMoney()
    return when {
        !isItemAllowed(draft.item) -> OrderRequestError.ItemNotAllowed()
        draft.amount !in minAmount..maxAmount -> OrderRequestError.AmountOutOfRange(minAmount, maxAmount)
        draft.reward !in minMoney..maxMoney -> OrderRequestError.RewardOutOfRange(minMoney, maxMoney)
        else -> null
    }
}
