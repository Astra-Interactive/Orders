package ru.astrainteractive.astraorders.di

import org.bukkit.Bukkit
import org.bukkit.entity.Player
import ru.astrainteractive.astralibs.lifecycle.Lifecycle
import ru.astrainteractive.astralibs.lifecycle.LifecyclePlugin
import ru.astrainteractive.astralibs.lifecycle.asLifecycle
import ru.astrainteractive.astraorders.command.di.CommandModule
import ru.astrainteractive.astraorders.core.di.BukkitCoreModule
import ru.astrainteractive.astraorders.data.exposed.di.ExposedModule
import ru.astrainteractive.astraorders.eventbukkit.di.EventModule
import ru.astrainteractive.astraorders.gui.bukkit.di.BukkitGuiModule
import ru.astrainteractive.astraorders.integrationpapi.di.PapiModule
import ru.astrainteractive.astraorders.itemsearch.di.ItemSearchModule
import ru.astrainteractive.astraorders.order.api.di.OrderModule
import ru.astrainteractive.astraorders.order.bukkit.di.OrderBukkitModule
import ru.astrainteractive.astraorders.service.di.ServiceModule

internal class RootModule(plugin: LifecyclePlugin) {
    private val coreModule = BukkitCoreModule.Default(plugin)

    private val exposedModule = ExposedModule(
        dispatchers = coreModule.dispatchers,
        yamlStringFormat = coreModule.yamlStringFormat,
        dataFolder = plugin.dataFolder,
        ioScope = coreModule.ioScope
    )

    private val orderBukkitModule = OrderBukkitModule(coreModule)

    private val itemSearchModule = ItemSearchModule(
        coreModule = coreModule,
        dataFolder = plugin.dataFolder,
        minecraftVersion = Bukkit.getMinecraftVersion(),
        serverClassLoader = plugin.server.javaClass.classLoader
    )

    private val orderModule = OrderModule(
        coreModule = coreModule,
        dataModule = exposedModule,
        platformModule = orderBukkitModule
    )

    private val bukkitGuiModule = BukkitGuiModule(
        coreModule = coreModule,
        orderModule = orderModule,
        dataModule = exposedModule,
        platformModule = orderBukkitModule,
        itemSearchModule = itemSearchModule
    )

    private val serviceModule = ServiceModule(
        coreModule = coreModule,
        orderModule = orderModule,
        dataModule = exposedModule,
        platformModule = orderBukkitModule
    )

    private val eventModule = EventModule(
        plugin = plugin,
        coreModule = coreModule,
        orderModule = orderModule,
        itemSearchModule = itemSearchModule
    )

    private val papiModule = PapiModule(
        coreModule = coreModule,
        orderModule = orderModule,
        dataModule = exposedModule
    )

    private val commandModule = CommandModule(
        coreModule = coreModule,
        orderModule = orderModule,
        dataModule = exposedModule,
        platformModule = orderBukkitModule,
        guiModule = bukkitGuiModule.guiModule,
        router = bukkitGuiModule.router
    )

    private val childLifecycle: Lifecycle = listOf(
        coreModule.lifecycle,
        itemSearchModule.lifecycle,
        exposedModule.lifecycle,
        eventModule.lifecycle,
        serviceModule.lifecycle,
        papiModule.lifecycle,
        commandModule.lifecycle
    ).asLifecycle(logger = coreModule)

    val lifecycle: Lifecycle = Lifecycle.Lambda(
        onEnable = { childLifecycle.onEnable() },
        onReload = {
            Bukkit.getOnlinePlayers().forEach(Player::closeInventory)
            childLifecycle.onReload()
        },
        onDisable = {
            Bukkit.getOnlinePlayers().forEach(Player::closeInventory)
            childLifecycle.onDisable()
        }
    )
}
