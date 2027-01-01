package ru.astrainteractive.astraorders.order.bukkit.mojang

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.async
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import ru.astrainteractive.astraorders.order.api.api.ItemNameSource
import ru.astrainteractive.klibs.mikro.core.coroutines.propagateCancellationException
import ru.astrainteractive.klibs.mikro.core.dispatchers.KotlinDispatchers
import ru.astrainteractive.klibs.mikro.core.logging.JUtiltLogger
import ru.astrainteractive.klibs.mikro.core.logging.Logger
import java.io.File
import java.nio.file.Files
import java.nio.file.StandardCopyOption
import java.util.Locale
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap

internal class MojangItemNameSource(
    private val languageClient: MojangLanguageClient,
    private val folder: File,
    private val ioScope: CoroutineScope,
    private val dispatchers: KotlinDispatchers
) : ItemNameSource,
    Logger by JUtiltLogger("AstraOrders-MojangItemNameSource") {
    private val namesByLanguage = ConcurrentHashMap<String, Deferred<Map<String, String>>>()

    private fun String.toItemNames(): Map<String, String> {
        val translations = Json.decodeFromString<Map<String, String>>(this)
        return translations.filterKeys { key -> key.startsWith("item.") || key.startsWith("block.") }
    }

    private suspend fun download(language: String, file: File) {
        withContext(dispatchers.IO) {
            val url = languageClient.fetchLanguageUrl(language)
                .onFailure { t ->
                    error(t) {
                        "Could not find the $language item names, started from ${MojangLanguageClient.MANIFEST_URL}. " +
                            "Items are not searched in this language. Run /orders reload to try again. " +
                            "To add the file by hand, save minecraft/lang/$language.json of the game " +
                            "as ${file.absolutePath} first"
                    }
                }
                .getOrElse { return@withContext }
            if (url == null) {
                info { "Mojang has no $language item names" }
                return@withContext
            }
            languageClient.fetch(url)
                .mapCatching { text ->
                    text.toItemNames()
                    folder.mkdirs()
                    val partFile = folder.resolve("$language.${UUID.randomUUID()}.part").toPath()
                    Files.writeString(partFile, text)
                    Files.move(
                        partFile,
                        file.toPath(),
                        StandardCopyOption.ATOMIC_MOVE
                    )
                }
                .propagateCancellationException()
                .onFailure { t ->
                    error(t) {
                        "Could not download the $language item names. Items are not searched in this language. " +
                            "Run /orders reload to try again. To add the file by hand, download $url, save it as " +
                            "${file.absolutePath} first"
                    }
                }
        }
    }

    private suspend fun readNames(language: String): Map<String, String> {
        return withContext(dispatchers.IO) {
            val file = folder.resolve("$language.json")
            if (!file.exists()) download(language, file)
            if (!file.exists()) return@withContext emptyMap()
            runCatching { file.readText().toItemNames() }
                .propagateCancellationException()
                .onFailure { t -> error(t) { "Could not read ${file.absolutePath}, delete it to download it again" } }
                .getOrDefault(emptyMap())
        }
    }

    override suspend fun loadNames(locale: Locale): Map<String, String> {
        val language = locale.toString().lowercase()
        if (language == ENGLISH) return emptyMap()
        if (!LANGUAGE_CODE.matches(language)) {
            info { "$language is not a Minecraft language code, items are searched by English names and ids" }
            return emptyMap()
        }
        return namesByLanguage
            .computeIfAbsent(language) { ioScope.async { readNames(language) } }
            .await()
    }

    fun forget() {
        namesByLanguage.clear()
    }

    companion object {
        private const val ENGLISH = "en_us"
        private val LANGUAGE_CODE = Regex("[a-z]{2,4}(_[a-z]{2,4})?")
    }
}
