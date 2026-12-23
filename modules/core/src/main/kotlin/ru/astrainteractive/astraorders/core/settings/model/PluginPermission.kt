package ru.astrainteractive.astraorders.core.settings.model

import ru.astrainteractive.astralibs.server.permission.Permission

sealed class PluginPermission(override val value: String) : Permission {
    data object Use : PluginPermission("astra_orders.use")
    data object Create : PluginPermission("astra_orders.create")
    data object CreateMax : PluginPermission("astra_orders.create_max")
    data object Deliver : PluginPermission("astra_orders.deliver")
    data object Broadcast : PluginPermission("astra_orders.broadcast")
    data object Admin : PluginPermission("astra_orders.admin")
    data object Reload : PluginPermission("astra_orders.reload")
}
