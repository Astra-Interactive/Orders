package ru.astrainteractive.astraorders.gui.bukkit.order.util

import ru.astrainteractive.astralibs.localization.component.LocalizableComponent
import ru.astrainteractive.astralibs.localization.component.PlaceholderReplacement
import ru.astrainteractive.astralibs.localization.component.replace
import ru.astrainteractive.astralibs.localization.component.replaceAll
import ru.astrainteractive.astraorders.data.dao.order.model.Order
import ru.astrainteractive.astraorders.data.dao.order.util.computeRefund
import ru.astrainteractive.astraorders.data.dao.order.util.toText
import ru.astrainteractive.astraorders.gui.bukkit.context.api.MenuContext
import ru.astrainteractive.astraorders.order.api.util.toDisplayName
import ru.astrainteractive.astraorders.order.api.util.toText
import java.math.RoundingMode

private const val CENTS_SCALE = 2

private fun Order.computePriceText(): String {
    return reward.cents.toBigDecimal()
        .movePointLeft(CENTS_SCALE)
        .divide(
            amount.toBigDecimal(),
            CENTS_SCALE,
            RoundingMode.HALF_UP
        )
        .stripTrailingZeros()
        .toPlainString()
}

internal fun MenuContext.createOrderLore(order: Order): List<LocalizableComponent> {
    val info = translation.orderInfo
    return listOf(
        info.customer.replace("%customer%", order.customer.toDisplayName(translation)),
        info.progress.replaceAll(
            PlaceholderReplacement.plain("%delivered%", "${order.acceptedAmount}"),
            PlaceholderReplacement.plain("%amount%", "${order.amount}")
        ),
        info.reward.replaceAll(
            PlaceholderReplacement.plain("%reward%", order.reward.toText()),
            PlaceholderReplacement.plain("%price%", order.computePriceText())
        ),
        info.rewardLeft.replace("%money%", order.computeRefund().toText()),
        info.timeLeft.replace("%time%", order.expiresAt.minus(clock.now()).toText(translation.time))
    )
}
