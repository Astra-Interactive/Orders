package ru.astrainteractive.astraorders.itemsearch.file

import kotlinx.coroutines.future.await
import kotlinx.coroutines.withTimeoutOrNull
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import ru.astrainteractive.astraorders.itemsearch.model.ItemSearchError
import ru.astrainteractive.klibs.mikro.core.coroutines.propagateCancellationException
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URI
import java.net.http.HttpClient
import java.net.http.HttpRequest
import java.net.http.HttpResponse
import kotlin.Result.Companion.success
import kotlin.time.Duration.Companion.seconds

internal class MojangLanguageClient(
    private val httpClient: HttpClient,
    private val minecraftVersion: String
) {
    private suspend fun request(url: String): String {
        val request = HttpRequest.newBuilder(URI.create(url)).build()
        val pendingResponse = httpClient.sendAsync(request, HttpResponse.BodyHandlers.ofString())
        val response = try {
            withTimeoutOrNull(REQUEST_TIMEOUT) { pendingResponse.copy().await() }
        } finally {
            pendingResponse.cancel(true)
        }
        if (response == null) throw IOException("$url did not answer in $REQUEST_TIMEOUT")
        if (response.statusCode() != HttpURLConnection.HTTP_OK) {
            throw IOException("$url answered ${response.statusCode()}")
        }
        return response.body()
    }

    private suspend fun requestJson(url: String): JsonObject = Json.parseToJsonElement(request(url)).jsonObject

    private fun JsonObject.readText(key: String): String = getValue(key).jsonPrimitive.content

    suspend fun fetchLanguageUrl(language: String): Result<String?> {
        return runCatching {
            val version = requestJson(MANIFEST_URL)
                .getValue("versions")
                .jsonArray
                .map(JsonElement::jsonObject)
                .firstOrNull { version -> version.readText("id") == minecraftVersion }
            checkNotNull(version) { "Mojang does not list Minecraft $minecraftVersion" }
            val assetIndex = requestJson(version.readText("url")).getValue("assetIndex").jsonObject
            val asset = requestJson(assetIndex.readText("url"))
                .getValue("objects")
                .jsonObject["minecraft/lang/$language.json"]
            val hash = asset?.jsonObject?.readText("hash")
            hash?.let { "$RESOURCES_URL/${hash.take(HASH_FOLDER_LENGTH)}/$hash" }
        }
            .propagateCancellationException()
            .fold(onSuccess = ::success, onFailure = { t -> Result.failure(ItemSearchError.DownloadFailed(t)) })
    }

    suspend fun fetchItemNames(url: String): Result<Map<String, String>> {
        return runCatching { Json.decodeFromString<Map<String, String>>(request(url)) }
            .propagateCancellationException()
            .fold(onSuccess = ::success, onFailure = { t -> Result.failure(ItemSearchError.DownloadFailed(t)) })
    }

    companion object {
        const val MANIFEST_URL = "https://piston-meta.mojang.com/mc/game/version_manifest_v2.json"
        private const val RESOURCES_URL = "https://resources.download.minecraft.net"
        private const val HASH_FOLDER_LENGTH = 2
        private val REQUEST_TIMEOUT = 30.seconds
    }
}
