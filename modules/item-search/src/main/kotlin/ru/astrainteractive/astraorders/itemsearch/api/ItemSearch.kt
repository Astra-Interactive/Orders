package ru.astrainteractive.astraorders.itemsearch.api

import ru.astrainteractive.astraorders.itemsearch.model.SearchItem

interface ItemSearch {
    suspend fun synchronize(languageCode: String)

    suspend fun search(query: String, languageCode: String): List<SearchItem>

    suspend fun findByKey(key: String): SearchItem?

    suspend fun findByMaterial(query: String): List<SearchItem>

    suspend fun findByEnglishName(query: String): List<SearchItem>

    suspend fun findByLocalizedName(query: String, languageCode: String): List<SearchItem>
}
