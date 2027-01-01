package ru.astrainteractive.astraorders.eventbukkit.event

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.filterIsInstance
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.merge
import kotlinx.coroutines.launch
import org.bukkit.event.player.PlayerJoinEvent
import org.bukkit.event.player.PlayerLocaleChangeEvent
import org.bukkit.plugin.Plugin
import ru.astrainteractive.astralibs.event.flowEvent
import ru.astrainteractive.astraorders.itemsearch.api.ItemSearch
import ru.astrainteractive.astraorders.itemsearch.util.toLanguageCode

internal class PlayerLanguageEvent(
    plugin: Plugin,
    mainScope: CoroutineScope,
    ioScope: CoroutineScope,
    itemSearch: ItemSearch
) {
    val synchronizationJob: Job = mainScope.launch(start = CoroutineStart.LAZY) {
        val joinLocales = flowEvent<PlayerJoinEvent>(plugin = plugin)
            .filterIsInstance<PlayerJoinEvent>()
            .map { event -> event.player.locale() }
        val changedLocales = flowEvent<PlayerLocaleChangeEvent>(plugin = plugin)
            .filterIsInstance<PlayerLocaleChangeEvent>()
            .map(PlayerLocaleChangeEvent::locale)
        merge(joinLocales, changedLocales)
            .collect { locale -> ioScope.launch { itemSearch.synchronize(locale.toLanguageCode()) } }
    }
}
