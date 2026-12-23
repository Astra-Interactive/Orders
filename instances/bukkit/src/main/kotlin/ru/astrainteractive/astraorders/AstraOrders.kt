package ru.astrainteractive.astraorders

import ru.astrainteractive.astralibs.lifecycle.LifecyclePlugin
import ru.astrainteractive.astraorders.di.RootModule

class AstraOrders : LifecyclePlugin() {
    private val rootModule by lazy { RootModule(this) }

    override fun onEnable() {
        rootModule.lifecycle.onEnable()
    }

    override fun onDisable() {
        rootModule.lifecycle.onDisable()
    }

    override fun onReload() {
        rootModule.lifecycle.onReload()
    }
}
