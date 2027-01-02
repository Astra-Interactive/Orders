package ru.astrainteractive.astraorders.core.di

import ru.astrainteractive.astralibs.command.api.brigadier.command.MultiplatformCommand
import ru.astrainteractive.astralibs.command.api.registrar.CommandRegistrarContext
import ru.astrainteractive.astralibs.economy.EconomyFacadeResolver
import ru.astrainteractive.astralibs.lifecycle.Lifecycle
import ru.astrainteractive.astralibs.server.bridge.PlatformServer
import ru.astrainteractive.astralibs.server.plugin.PluginStatusProvider
import kotlin.time.Clock

interface CoreModule : CoroutineModule, SettingsModule {
    val lifecycle: Lifecycle
    val lifecyclePlugin: Lifecycle

    val economyFacadeResolver: EconomyFacadeResolver
    val pluginStatusProvider: PluginStatusProvider
    val multiplatformCommand: MultiplatformCommand
    val commandRegistrarContext: CommandRegistrarContext
    val platformServer: PlatformServer
    val clock: Clock
}
