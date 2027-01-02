package ru.astrainteractive.astraorders.core.di

import kotlinx.serialization.StringFormat
import ru.astrainteractive.astraorders.core.settings.model.PluginConfig
import ru.astrainteractive.astraorders.core.settings.model.PluginTranslation
import ru.astrainteractive.klibs.kstorage.api.CachedKrate

interface SettingsModule {
    val configKrate: CachedKrate<PluginConfig>
    val pluginTranslationKrate: CachedKrate<PluginTranslation>
    val yamlStringFormat: StringFormat
}
