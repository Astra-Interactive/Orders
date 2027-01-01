package ru.astrainteractive.astraorders.itemsearch.file

import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import ru.astrainteractive.astraorders.itemsearch.api.ItemSearch
import ru.astrainteractive.astraorders.itemsearch.model.SearchItem
import ru.astrainteractive.astraorders.itemsearch.util.hasKey
import ru.astrainteractive.astraorders.itemsearch.util.hasMaterial
import ru.astrainteractive.astraorders.itemsearch.util.hasName
import ru.astrainteractive.astraorders.itemsearch.util.toSearchItems
import ru.astrainteractive.klibs.mikro.core.logging.JUtiltLogger
import ru.astrainteractive.klibs.mikro.core.logging.Logger

internal class MojangItemSearch(
    private val languageClient: MojangLanguageClient,
    private val serverLanguageReader: ServerLanguageReader,
    private val languageFileStorage: LanguageFileStorage
) : ItemSearch,
    Logger by JUtiltLogger("AstraOrders-MojangItemSearch") {
    private val downloadMutex = Mutex()

    private fun resolveLanguage(languageCode: String): String? {
        return languageCode.lowercase().takeIf(LANGUAGE_CODE::matches)
    }

    private suspend fun download(language: String) {
        val path = languageFileStorage.resolveFile(language).absolutePath
        val url = languageClient.fetchLanguageUrl(language)
            .onFailure { t ->
                error(t) {
                    "Could not find the $language item names, started from ${MojangLanguageClient.MANIFEST_URL}. " +
                        "$RETRY_HINT To add the file by hand, save minecraft/lang/$language.json of the game as $path"
                }
            }
            .getOrElse { return }
        if (url == null) {
            info { "Mojang has no $language item names" }
            return
        }
        val names = languageClient.fetchItemNames(url)
            .onFailure { t ->
                error(t) {
                    "Could not download the $language item names. " +
                        "$RETRY_HINT To add the file by hand, download $url, save it as $path"
                }
            }
            .getOrElse { return }
        languageFileStorage.saveItemNames(language, names)
            .onFailure { t -> error(t) { "Could not save the $language item names of $url as $path" } }
    }

    private suspend fun loadEnglishItems(): List<SearchItem> {
        return serverLanguageReader.loadItemNames()
            .onFailure { t -> error(t) { "Could not read ${ServerLanguageReader.LANGUAGE_PATH} of the server jar" } }
            .getOrDefault(emptyMap())
            .toSearchItems()
    }

    private suspend fun loadLocalizedItems(languageCode: String): List<SearchItem> {
        val language = resolveLanguage(languageCode)
        if (language == null || language == ENGLISH) return emptyList()
        return languageFileStorage.loadItemNames(language)
            .onFailure { t ->
                val path = languageFileStorage.resolveFile(language).absolutePath
                error(t) { "Could not read $path, delete it to download it again. $RETRY_HINT" }
            }
            .getOrDefault(emptyMap())
            .toSearchItems()
    }

    override suspend fun synchronize(languageCode: String) {
        val language = resolveLanguage(languageCode)
        if (language == null) {
            info { "$languageCode is not a Minecraft language code, items are searched by English names and ids" }
            return
        }
        if (language == ENGLISH) return
        downloadMutex.withLock {
            if (!languageFileStorage.hasItemNames(language)) download(language)
        }
    }

    override suspend fun findByKey(key: String): SearchItem? {
        return loadEnglishItems().firstOrNull { item -> item.hasKey(key) }
    }

    override suspend fun findByMaterial(query: String): List<SearchItem> {
        return loadEnglishItems().filter { item -> item.hasMaterial(query) }
    }

    override suspend fun findByEnglishName(query: String): List<SearchItem> {
        return loadEnglishItems().filter { item -> item.hasName(query) }
    }

    override suspend fun findByLocalizedName(query: String, languageCode: String): List<SearchItem> {
        if (resolveLanguage(languageCode) == ENGLISH) return findByEnglishName(query)
        return loadLocalizedItems(languageCode).filter { item -> item.hasName(query) }
    }

    override suspend fun search(query: String, languageCode: String): List<SearchItem> {
        val items = loadEnglishItems() + loadLocalizedItems(languageCode)
        val found = if (':' in query) {
            items.filter { item -> item.hasKey(query) }
        } else {
            items.filter { item -> item.hasMaterial(query) || item.hasName(query) }
        }
        return found.distinctBy(SearchItem::key)
    }

    companion object {
        private const val ENGLISH = "en_us"
        private const val RETRY_HINT = "Items are not searched in this language, " +
            "the download is repeated on reload for the language of the config and on join of a player who uses it."
        private val LANGUAGE_CODE = Regex("[a-z]{2,4}(_[a-z]{2,4})?")
    }
}
