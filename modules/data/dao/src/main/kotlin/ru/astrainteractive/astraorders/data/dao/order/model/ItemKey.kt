package ru.astrainteractive.astraorders.data.dao.order.model

@JvmInline
value class ItemKey(val value: String) {
    init {
        require(value.isNotBlank()) { "An item key must not be blank" }
    }
}
