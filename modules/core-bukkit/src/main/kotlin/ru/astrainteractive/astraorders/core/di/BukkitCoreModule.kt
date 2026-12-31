package ru.astrainteractive.astraorders.core.di

import com.charleskorn.kaml.PolymorphismStyle
import com.charleskorn.kaml.Yaml
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.serialization.StringFormat
import ru.astrainteractive.astralibs.command.api.brigadier.command.MultiplatformCommand
import ru.astrainteractive.astralibs.command.api.brigadier.command.PaperMultiplatformCommands
import ru.astrainteractive.astralibs.command.api.registrar.CommandRegistrarContext
import ru.astrainteractive.astralibs.command.api.registrar.PaperCommandRegistrarContext
import ru.astrainteractive.astralibs.coroutines.DefaultBukkitDispatchers
import ru.astrainteractive.astralibs.coroutines.withTimings
import ru.astrainteractive.astralibs.event.EventListener
import ru.astrainteractive.astralibs.lifecycle.Lifecycle
import ru.astrainteractive.astralibs.lifecycle.LifecyclePlugin
import ru.astrainteractive.astralibs.menu.event.DefaultInventoryClickEvent
import ru.astrainteractive.astralibs.server.bridge.BukkitPlatformServer
import ru.astrainteractive.astralibs.server.bridge.PlatformServer
import ru.astrainteractive.astralibs.util.YamlStringFormat
import ru.astrainteractive.astralibs.util.parseOrWriteIntoDefault
import ru.astrainteractive.astraorders.core.economy.api.CurrencyEconomyProviderResolver
import ru.astrainteractive.astraorders.core.economy.vault.VaultCurrencyEconomyProviderResolver
import ru.astrainteractive.astraorders.core.settings.model.PluginConfig
import ru.astrainteractive.astraorders.core.settings.model.PluginTranslation
import ru.astrainteractive.klibs.kstorage.api.CachedKrate
import ru.astrainteractive.klibs.kstorage.api.asCachedKrate
import ru.astrainteractive.klibs.kstorage.api.impl.DefaultMutableKrate
import ru.astrainteractive.klibs.mikro.core.coroutines.CoroutineFeature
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

        override val inventoryClickEventListener = DefaultInventoryClickEvent()

        override val yamlStringFormat: StringFormat = YamlStringFormat(
            configuration = Yaml.default.configuration.copy(
                encodeDefaults = true,
                strictMode = false,
                polymorphismStyle = PolymorphismStyle.Property
            ),
        )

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

        override val ioScope = CoroutineFeature
            .Default(dispatchers.IO + SupervisorJob() + buildCoroutineExceptionHandler())
            .withTimings()

        override val mainScope: CoroutineScope by lazy {
            CoroutineFeature
                .Default(dispatchers.Main + SupervisorJob() + buildCoroutineExceptionHandler())
                .withTimings()
        }

        override val unconfinedScope: CoroutineScope = CoroutineFeature
            .Default(dispatchers.Unconfined + SupervisorJob() + buildCoroutineExceptionHandler())
            .withTimings()

        override val commandRegistrarContext: CommandRegistrarContext = PaperCommandRegistrarContext(
            mainScope = unconfinedScope,
            plugin = lifecyclePlugin
        )

        override val economyProviderFactory: CurrencyEconomyProviderResolver = VaultCurrencyEconomyProviderResolver(
            lifecyclePlugin
        )

        override val lifecycle: Lifecycle by lazy {
            Lifecycle.Lambda(
                onEnable = {
                    inventoryClickEventListener.onEnable(lifecyclePlugin)
                },
                onDisable = {
                    inventoryClickEventListener.onDisable()
                    unconfinedScope.cancel()
                    ioScope.cancel()
                    mainScope.cancel()
                },
                onReload = {
                    configKrate.getValue()
                    pluginTranslationKrate.getValue()
                }
            )
        }

        private fun buildCoroutineExceptionHandler(): CoroutineExceptionHandler {
            return CoroutineExceptionHandler { _, t ->
                val logger = JUtiltLogger("AstraOrders-CoroutineExceptionHandler")
                logger.error(t) { "Error happened inside global coroutine scope!" }
            }
        }
    }
}
