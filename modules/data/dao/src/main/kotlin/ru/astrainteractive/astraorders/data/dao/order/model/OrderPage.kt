package ru.astrainteractive.astraorders.data.dao.order.model

data class OrderPage(
    val orders: List<Order>,
    val totalAmount: Int
)
