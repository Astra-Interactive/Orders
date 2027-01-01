package ru.astrainteractive.astraorders.order.bukkit.mojang

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URI
import java.net.http.HttpClient
import java.net.http.HttpRequest
import java.net.http.HttpResponse
import java.util.concurrent.TimeUnit
import kotlin.time.Duration.Companion.seconds

internal class MojangLanguageClient(
    private val httpClient: HttpClient,
    private val minecraftVersion: String
) {
    private fun request(url: String): String {
        val request = HttpRequest.newBuilder(URI.create(url)).build()
        val pendingResponse = httpClient.sendAsync(request, HttpResponse.BodyHandlers.ofString())
        val response = try {
            pendingResponse.get(REQUEST_TIMEOUT.inWholeSeconds, TimeUnit.SECONDS)
        } finally {
            pendingResponse.cancel(true)
        }
        if (response.statusCode() != HttpURLConnection.HTTP_OK) {
            throw IOException("$url answered ${response.statusCode()}")
        }
        return response.body()
    }

    private fun requestJson(url: String): JsonObject = Json.parseToJsonElement(request(url)).jsonObject

    private fun JsonObject.readText(key: String): String = getValue(key).jsonPrimitive.content

    fun fetchLanguageUrl(language: String): Result<String?> {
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
    }

    fun fetch(url: String): Result<String> = runCatching { request(url) }

    companion object {
        const val MANIFEST_URL = "https://piston-meta.mojang.com/mc/game/version_manifest_v2.json"
        private const val RESOURCES_URL = "https://resources.download.minecraft.net"
        private const val HASH_FOLDER_LENGTH = 2
        private val REQUEST_TIMEOUT = 30.seconds
    }
}
