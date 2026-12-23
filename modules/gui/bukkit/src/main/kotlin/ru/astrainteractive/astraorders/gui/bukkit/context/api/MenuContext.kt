package ru.astrainteractive.astraorders.gui.bukkit.context.api

import net.kyori.adventure.text.Component
import net.kyori.adventure.text.format.TextDecoration
import ru.astrainteractive.astralibs.localization.component.LocalizableComponent
import ru.astrainteractive.astralibs.server.player.OnlineKPlayer
import ru.astrainteractive.astraorders.core.di.CoreModule
import ru.astrainteractive.astraorders.core.settings.model.PluginConfig
import ru.astrainteractive.astraorders.core.settings.model.PluginTranslation
import ru.astrainteractive.astraorders.gui.api.action.api.SoundPlayer
import ru.astrainteractive.astraorders.order.api.api.ItemCatalog
import ru.astrainteractive.astraorders.order.api.di.OrderPlatformModule
import ru.astrainteractive.klibs.kstorage.api.getValue
import ru.astrainteractive.klibs.mikro.core.dispatchers.KotlinDispatchers
import kotlin.time.Clock

internal interface MenuContext {
    val player: OnlineKPlayer
    val config: PluginConfig
    val translation: PluginTranslation
    val itemCatalog: ItemCatalog
    val soundPlayer: SoundPlayer
    val dispatchers: KotlinDispatchers
    val clock: Clock

    fun render(text: LocalizableComponent): Component

    class Default(
        coreModule: CoreModule,
        platformModule: OrderPlatformModule,
        override val soundPlayer: SoundPlayer,
        override val player: OnlineKPlayer
    ) : MenuContext {
        override val config by coreModule.configKrate
        override val translation by coreModule.pluginTranslationKrate
        override val itemCatalog = platformModule.itemCatalog
        override val dispatchers = coreModule.dispatchers
        override val clock = coreModule.clock

        override fun render(text: LocalizableComponent): Component {
            return text.toComponent(player.locale)
                .decorationIfAbsent(TextDecoration.ITALIC, TextDecoration.State.FALSE)
        }
    }
}
