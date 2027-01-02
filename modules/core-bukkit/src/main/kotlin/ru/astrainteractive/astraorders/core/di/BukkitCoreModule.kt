package ru.astrainteractive.astraorders.core.di

import kotlinx.coroutines.CoroutineScope
import kotlinx.serialization.StringFormat
import ru.astrainteractive.astralibs.command.api.brigadier.command.MultiplatformCommand
import ru.astrainteractive.astralibs.command.api.brigadier.command.PaperMultiplatformCommands
import ru.astrainteractive.astralibs.command.api.registrar.CommandRegistrarContext
import ru.astrainteractive.astralibs.command.api.registrar.PaperCommandRegistrarContext
import ru.astrainteractive.astralibs.coroutines.DefaultBukkitDispatchers
import ru.astrainteractive.astralibs.coroutines.DefaultCoroutineScopes
import ru.astrainteractive.astralibs.economy.EconomyFacadeResolver
import ru.astrainteractive.astralibs.economy.VaultEconomyFacadeResolver
import ru.astrainteractive.astralibs.event.EventListener
import ru.astrainteractive.astralibs.lifecycle.Lifecycle
import ru.astrainteractive.astralibs.lifecycle.LifecyclePlugin
import ru.astrainteractive.astralibs.lifecycle.compositeLifecycle
import ru.astrainteractive.astralibs.menu.event.DefaultInventoryClickEvent
import ru.astrainteractive.astralibs.server.bridge.BukkitPlatformServer
import ru.astrainteractive.astralibs.server.bridge.PlatformServer
import ru.astrainteractive.astralibs.server.plugin.PluginStatusProvider
import ru.astrainteractive.astralibs.server.plugin.asPluginStatusProvider
import ru.astrainteractive.astralibs.util.YamlStringFormat
import ru.astrainteractive.astralibs.util.parseOrWriteIntoDefault
import ru.astrainteractive.astraorders.core.settings.model.PluginConfig
import ru.astrainteractive.astraorders.core.settings.model.PluginTranslation
import ru.astrainteractive.klibs.kstorage.api.CachedKrate
import ru.astrainteractive.klibs.kstorage.api.asCachedKrate
import ru.astrainteractive.klibs.kstorage.api.impl.DefaultMutableKrate
import ru.astrainteractive.klibs.mikro.core.logging.JUtiltLogger
import ru.astrainteractive.klibs.mikro.core.logging.Logger
import kotlin.time.Clock

interface BukkitCoreModule : CoreModule {

    override val lifecyclePlugin: LifecyclePlugin
    val inventoryClickEventListener: EventListener

    class Default(override val lifecyclePlugin: LifecyclePlugin) :
        BukkitCoreModule,
        Logger by JUtiltLogger("AstraOrders-BukkitCoreModule") {

        override val clock: Clock = Clock.System
        override val multiplatformCommand = MultiplatformCommand(PaperMultiplatformCommands())
        override val platformServer: PlatformServer = BukkitPlatformServer()
        override val pluginStatusProvider: PluginStatusProvider = lifecyclePlugin.server.pluginManager
            .asPluginStatusProvider()

        override val inventoryClickEventListener = DefaultInventoryClickEvent()

        override val yamlStringFormat: StringFormat = YamlStringFormat.withPropertyPolymorphism()

        override val configKrate: CachedKrate<PluginConfig> = DefaultMutableKrate(
            factory = ::PluginConfig,
            loader = {
                yamlStringFormat.parseOrWriteIntoDefault(
                    file = lifecyclePlugin.dataFolder.resolve("config.yml"),
                    logger = this,
                    default = ::PluginConfig
                )
            }
        ).asCachedKrate()

        override val pluginTranslationKrate: CachedKrate<PluginTranslation> = DefaultMutableKrate(
            factory = ::PluginTranslation,
            loader = {
                yamlStringFormat.parseOrWriteIntoDefault(
                    file = lifecyclePlugin.dataFolder.resolve("translations.yml"),
                    logger = this,
                    default = ::PluginTranslation
                )
            }
        ).asCachedKrate()

        override val dispatchers = DefaultBukkitDispatchers(lifecyclePlugin)

        private val coroutineScopes = DefaultCoroutineScopes(
            dispatchers = dispatchers,
            logger = JUtiltLogger("AstraOrders-CoroutineExceptionHandler")
        )

        override val ioScope: CoroutineScope = coroutineScopes.ioScope

        override val mainScope: CoroutineScope
            get() = coroutineScopes.mainScope

        override val unconfinedScope: CoroutineScope = coroutineScopes.unconfinedScope

        override val commandRegistrarContext: CommandRegistrarContext = PaperCommandRegistrarContext(
            mainScope = unconfinedScope,
            plugin = lifecyclePlugin
        )

        override val economyFacadeResolver: EconomyFacadeResolver = VaultEconomyFacadeResolver(
            plugin = lifecyclePlugin,
            pluginStatusProvider = pluginStatusProvider,
            logger = JUtiltLogger("AstraOrders-EconomyFacadeResolver")
        )

        private val inventoryLifecycle: Lifecycle = Lifecycle.Lambda(
            onEnable = { inventoryClickEventListener.onEnable(lifecyclePlugin) },
            onDisable = { inventoryClickEventListener.onDisable() }
        )

        private val settingsLifecycle: Lifecycle = Lifecycle.Lambda(
            onReload = {
                configKrate.getValue()
                pluginTranslationKrate.getValue()
            }
        )

        override val lifecycle: Lifecycle by lazy {
            compositeLifecycle(
                coroutineScopes,
                inventoryLifecycle,
                settingsLifecycle,
                logger = this
            )
        }
    }
}
