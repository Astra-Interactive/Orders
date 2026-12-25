package ru.astrainteractive.astraorders.core.di

import kotlinx.serialization.StringFormat
import ru.astrainteractive.astralibs.command.api.brigadier.command.MultiplatformCommand
import ru.astrainteractive.astralibs.command.api.registrar.CommandRegistrarContext
import ru.astrainteractive.astralibs.lifecycle.Lifecycle
import ru.astrainteractive.astralibs.server.bridge.PlatformServer
import ru.astrainteractive.astraorders.core.economy.api.CurrencyEconomyProviderResolver
import ru.astrainteractive.astraorders.core.settings.model.PluginConfig
import ru.astrainteractive.astraorders.core.settings.model.PluginTranslation
import ru.astrainteractive.klibs.kstorage.api.CachedKrate
import kotlin.time.Clock

interface CoreModule : CoroutineModule {
    val lifecycle: Lifecycle
    val lifecyclePlugin: Lifecycle

    val configKrate: CachedKrate<PluginConfig>
    val pluginTranslationKrate: CachedKrate<PluginTranslation>
    val yamlStringFormat: StringFormat
    val economyProviderFactory: CurrencyEconomyProviderResolver
    val multiplatformCommand: MultiplatformCommand
    val commandRegistrarContext: CommandRegistrarContext
    val platformServer: PlatformServer
    val clock: Clock
}
