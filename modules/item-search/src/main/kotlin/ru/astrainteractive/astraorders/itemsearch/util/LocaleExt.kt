package ru.astrainteractive.astraorders.itemsearch.util

import java.util.Locale

fun Locale.toLanguageCode(): String {
    return toString().lowercase()
}
