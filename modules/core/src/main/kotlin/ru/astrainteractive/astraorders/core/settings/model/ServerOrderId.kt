package ru.astrainteractive.astraorders.core.settings.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
@JvmInline
value class ServerOrderId(
    @SerialName("value")
    val value: String
)
