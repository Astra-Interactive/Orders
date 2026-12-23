package ru.astrainteractive.astraorders.order.api.api

interface ServerConsole {
    suspend fun execute(commands: List<String>)
}
