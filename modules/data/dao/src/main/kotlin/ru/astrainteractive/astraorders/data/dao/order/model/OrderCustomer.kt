package ru.astrainteractive.astraorders.data.dao.order.model

sealed interface OrderCustomer {
    data class Player(val player: OrderPlayer) : OrderCustomer
    data class Server(val key: ServerOrderKey) : OrderCustomer
}
