package ru.astrainteractive.astraorders.itemsearch.di

import kotlinx.coroutines.launch
import ru.astrainteractive.astralibs.lifecycle.Lifecycle
import ru.astrainteractive.astraorders.core.di.CoreModule
import ru.astrainteractive.astraorders.itemsearch.api.ItemSearch
import ru.astrainteractive.astraorders.itemsearch.file.LanguageFileStorage
import ru.astrainteractive.astraorders.itemsearch.file.MojangItemSearch
import ru.astrainteractive.astraorders.itemsearch.file.MojangLanguageClient
import ru.astrainteractive.astraorders.itemsearch.file.ServerLanguageReader
import ru.astrainteractive.astraorders.itemsearch.util.toLanguageCode
import java.io.File
import java.net.http.HttpClient

class ItemSearchModule(
    private val coreModule: CoreModule,
    dataFolder: File,
    minecraftVersion: String,
    serverClassLoader: ClassLoader
) {
    val itemSearch: ItemSearch = MojangItemSearch(
        languageClient = MojangLanguageClient(
            httpClient = HttpClient.newHttpClient(),
            minecraftVersion = minecraftVersion
        ),
        serverLanguageReader = ServerLanguageReader(
            serverClassLoader = serverClassLoader,
            ioDispatcher = coreModule.dispatchers.IO
        ),
        languageFileStorage = LanguageFileStorage(
            folder = dataFolder.resolve("lang").resolve(minecraftVersion),
            ioDispatcher = coreModule.dispatchers.IO
        )
    )

    val lifecycle: Lifecycle = Lifecycle.Lambda(
        onEnable = { launchSynchronization() },
        onReload = { launchSynchronization() }
    )

    private fun launchSynchronization() {
        coreModule.ioScope.launch {
            itemSearch.synchronize(coreModule.configKrate.cachedValue.itemNamesLocale.toLanguageCode())
        }
    }
}
