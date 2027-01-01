package ru.astrainteractive.astraorders.order.api.api

import java.util.Locale

interface ItemNameSource {
    suspend fun loadNames(locale: Locale): Map<String, String>
}
