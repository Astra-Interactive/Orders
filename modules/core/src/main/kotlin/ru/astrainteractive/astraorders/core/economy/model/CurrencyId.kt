package ru.astrainteractive.astraorders.core.economy.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
@JvmInline
value class CurrencyId(
    @SerialName("value")
    val value: String
)
