package ru.astrainteractive.astraorders.itemsearch.file

import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import ru.astrainteractive.astraorders.itemsearch.model.ItemSearchError
import ru.astrainteractive.klibs.mikro.core.coroutines.propagateCancellationException
import java.io.Reader
import kotlin.Result.Companion.success

internal class ServerLanguageReader(
    private val serverClassLoader: ClassLoader,
    private val ioDispatcher: CoroutineDispatcher
) {
    suspend fun loadItemNames(): Result<Map<String, String>> {
        return withContext(ioDispatcher) {
            val resource = serverClassLoader.getResourceAsStream(LANGUAGE_PATH)
                ?: return@withContext Result.failure(ItemSearchError.ServerFileMissing(LANGUAGE_PATH))
            runCatching {
                val text = resource.bufferedReader().use(Reader::readText)
                Json.decodeFromString<Map<String, String>>(text)
            }
                .propagateCancellationException()
                .fold(onSuccess = ::success, onFailure = { t -> Result.failure(ItemSearchError.ReadFailed(t)) })
        }
    }

    companion object {
        const val LANGUAGE_PATH = "assets/minecraft/lang/en_us.json"
    }
}
