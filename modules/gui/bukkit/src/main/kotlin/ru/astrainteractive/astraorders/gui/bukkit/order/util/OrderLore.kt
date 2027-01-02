package ru.astrainteractive.astraorders.gui.bukkit.order.util

import ru.astrainteractive.astralibs.localization.component.LocalizableComponent
import ru.astrainteractive.astralibs.localization.component.PlaceholderReplacement
import ru.astrainteractive.astralibs.localization.component.replace
import ru.astrainteractive.astralibs.localization.component.replaceAll
import ru.astrainteractive.astralibs.localization.duration.toLocalizableComponent
import ru.astrainteractive.astraorders.core.settings.model.PluginTranslation
import ru.astrainteractive.astraorders.data.dao.order.model.Order
import ru.astrainteractive.astraorders.data.dao.order.util.computeRefund
import ru.astrainteractive.astraorders.data.dao.order.util.toText
import ru.astrainteractive.astraorders.order.api.util.resolveCustomerName
import java.math.RoundingMode
import kotlin.time.Instant

private fun Order.computePriceText(): String {
    val centsScale = 2
    return reward.cents.toBigDecimal()
        .movePointLeft(centsScale)
        .divide(
            amount.toBigDecimal(),
            centsScale,
            RoundingMode.HALF_UP
        )
        .stripTrailingZeros()
        .toPlainString()
}

internal fun buildOrderLore(order: Order, translation: PluginTranslation, now: Instant): List<LocalizableComponent> {
    val info = translation.orderInfo
    return listOf(
        info.customer.replace("%customer%", resolveCustomerName(order.customer, translation)),
        info.progress.replaceAll(
            PlaceholderReplacement.plain("%delivered%", "${order.acceptedAmount}"),
            PlaceholderReplacement.plain("%amount%", "${order.amount}")
        ),
        info.reward.replaceAll(
            PlaceholderReplacement.plain("%reward%", order.reward.toText()),
            PlaceholderReplacement.plain("%price%", order.computePriceText())
        ),
        info.rewardLeft.replace("%money%", order.computeRefund().toText()),
        info.timeLeft.replace("%time%", order.expiresAt.minus(now).toLocalizableComponent(translation.time))
    )
}
