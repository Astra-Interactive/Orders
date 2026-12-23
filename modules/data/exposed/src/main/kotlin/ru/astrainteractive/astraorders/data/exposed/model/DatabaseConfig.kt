package ru.astrainteractive.astraorders.data.exposed.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import ru.astrainteractive.klibs.mikro.exposed.model.DatabaseConfiguration

@Serializable
internal data class DatabaseConfig(
    @SerialName("configuration")
    val configuration: DatabaseConfiguration
)
