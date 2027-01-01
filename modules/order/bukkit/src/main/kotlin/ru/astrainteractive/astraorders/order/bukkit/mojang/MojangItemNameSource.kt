package ru.astrainteractive.astraorders.order.bukkit.mojang

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.async
import kotlinx.serialization.json.Json
import ru.astrainteractive.astraorders.order.api.api.ItemNameSource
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
    private val ioScope: CoroutineScope
) : ItemNameSource,
    Logger by JUtiltLogger("AstraOrders-MojangItemNameSource") {
    private val namesByLanguage = ConcurrentHashMap<String, Deferred<Map<String, String>>>()

    private fun String.toItemNames(): Map<String, String> {
        val translations = Json.decodeFromString<Map<String, String>>(this)
        return translations.filterKeys { key -> key.startsWith("item.") || key.startsWith("block.") }
    }

    private fun download(language: String, file: File) {
        val url = languageClient.fetchLanguageUrl(language)
            .onFailure { t ->
                error(t) {
                    "Could not find the $language item names, started from ${MojangLanguageClient.MANIFEST_URL}. " +
                        "Items are not searched in this language. Run /orders reload to try again. " +
                        "To add the file by hand, save minecraft/lang/$language.json of the game " +
                        "as ${file.absolutePath} first"
                }
            }
            .getOrElse { return }
        if (url == null) {
            info { "Mojang has no $language item names" }
            return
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
            .onFailure { t ->
                error(t) {
                    "Could not download the $language item names. Items are not searched in this language. " +
                        "Run /orders reload to try again. To add the file by hand, download $url, save it as " +
                        "${file.absolutePath} first"
                }
            }
    }

    private fun readNames(language: String): Map<String, String> {
        val file = folder.resolve("$language.json")
        if (!file.exists()) download(language, file)
        if (!file.exists()) return emptyMap()
        return runCatching { file.readText() }
            .mapCatching { text -> text.toItemNames() }
            .onFailure { t -> error(t) { "Could not read ${file.absolutePath}, delete it to download it again" } }
            .getOrDefault(emptyMap())
    }

    override suspend fun loadNames(locale: Locale): Map<String, String> {
        val language = locale.toString().lowercase()
        if (language == ENGLISH || !LANGUAGE_CODE.matches(language)) return emptyMap()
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
