package ru.astrainteractive.astraorders.data.dao.order.model

@JvmInline
value class Money(val cents: Long) : Comparable<Money> {
    override fun compareTo(other: Money): Int = cents.compareTo(other.cents)

    init {
        require(cents >= 0) { "An amount of money must not be negative: $cents" }
    }

    companion object {
        const val SCALE = 2

        val Zero = Money(0)
    }
}
