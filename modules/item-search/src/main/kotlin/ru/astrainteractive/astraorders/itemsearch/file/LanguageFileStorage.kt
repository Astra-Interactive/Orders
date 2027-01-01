package ru.astrainteractive.astraorders.itemsearch.file

import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import ru.astrainteractive.astraorders.itemsearch.model.ItemSearchError
import ru.astrainteractive.klibs.mikro.core.coroutines.propagateCancellationException
import java.io.File
import java.nio.file.Files
import java.nio.file.StandardCopyOption
import kotlin.Result.Companion.success

internal class LanguageFileStorage(
    private val folder: File,
    private val ioDispatcher: CoroutineDispatcher
) {
    fun resolveFile(language: String): File = folder.resolve("$language.json")

    suspend fun hasItemNames(language: String): Boolean {
        return withContext(ioDispatcher) { resolveFile(language).exists() }
    }

    suspend fun loadItemNames(language: String): Result<Map<String, String>> {
        return withContext(ioDispatcher) {
            runCatching {
                val file = resolveFile(language)
                if (file.exists()) Json.decodeFromString<Map<String, String>>(file.readText()) else emptyMap()
            }
                .propagateCancellationException()
                .fold(onSuccess = ::success, onFailure = { t -> Result.failure(ItemSearchError.ReadFailed(t)) })
        }
    }

    suspend fun saveItemNames(language: String, names: Map<String, String>): Result<Unit> {
        return withContext(ioDispatcher) {
            runCatching {
                folder.mkdirs()
                val partFile = folder.resolve("$language.json.part")
                partFile.writeText(Json.encodeToString(names))
                Files.move(
                    partFile.toPath(),
                    resolveFile(language).toPath(),
                    StandardCopyOption.ATOMIC_MOVE
                )
                Unit
            }
                .propagateCancellationException()
                .fold(onSuccess = ::success, onFailure = { t -> Result.failure(ItemSearchError.SaveFailed(t)) })
        }
    }
}
