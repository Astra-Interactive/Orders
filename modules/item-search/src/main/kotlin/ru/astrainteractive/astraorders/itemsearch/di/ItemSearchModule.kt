package ru.astrainteractive.astraorders.itemsearch.di

import kotlinx.coroutines.launch
import ru.astrainteractive.astralibs.lifecycle.Lifecycle
import ru.astrainteractive.astraorders.core.di.CoreModule
import ru.astrainteractive.astraorders.itemsearch.api.ItemSearch
import ru.astrainteractive.astraorders.itemsearch.file.MojangItemSearch
import ru.astrainteractive.astraorders.itemsearch.file.MojangLanguageClient
import ru.astrainteractive.astraorders.itemsearch.model.SearchItem
import ru.astrainteractive.astraorders.itemsearch.util.toLanguageCode
import java.io.File
import java.net.http.HttpClient

class ItemSearchModule(
    private val coreModule: CoreModule,
    items: List<SearchItem>,
    dataFolder: File,
    minecraftVersion: String
) {
    val itemSearch: ItemSearch = MojangItemSearch(
        items = items,
        languageClient = MojangLanguageClient(
            httpClient = HttpClient.newHttpClient(),
            minecraftVersion = minecraftVersion
        ),
        folder = dataFolder.resolve("lang").resolve(minecraftVersion),
        ioScope = coreModule.ioScope,
        dispatchers = coreModule.dispatchers
    )

    val lifecycle: Lifecycle = Lifecycle.Lambda(onEnable = { preloadItemNames() }, onReload = { preloadItemNames() })

    private fun preloadItemNames() {
        coreModule.ioScope.launch {
            itemSearch.synchronize(coreModule.configKrate.cachedValue.itemNamesLocale.toLanguageCode())
        }
    }
}
