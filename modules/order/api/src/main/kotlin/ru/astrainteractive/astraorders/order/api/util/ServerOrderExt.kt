package ru.astrainteractive.astraorders.order.api.util

import ru.astrainteractive.astraorders.core.settings.model.PluginConfig
import ru.astrainteractive.astraorders.data.dao.order.model.ItemKey
import ru.astrainteractive.astraorders.data.dao.order.model.Order
import ru.astrainteractive.astraorders.data.dao.order.model.OrderStatus
import ru.astrainteractive.astraorders.data.dao.order.model.ServerOrderKey
import ru.astrainteractive.astraorders.data.dao.order.model.ServerOrderPlacement
import ru.astrainteractive.astraorders.data.dao.order.util.toMoney
import kotlin.time.Instant

internal fun PluginConfig.ServerOrder.toPlacement(now: Instant): ServerOrderPlacement {
    return ServerOrderPlacement(
        key = ServerOrderKey(id.value),
        item = ItemKey(item),
        amount = amount,
        reward = reward.toMoney(),
        createdAt = now,
        expiresAt = now + duration
    )
}

internal fun Order?.isRenewableAt(now: Instant): Boolean {
    if (this == null) return true
    return status != OrderStatus.ACTIVE && expiresAt <= now
}
