package ru.astrainteractive.astraorders.data.dao.order.util

import ru.astrainteractive.astraorders.data.dao.order.model.Money
import java.math.BigDecimal
import java.math.RoundingMode

private val MaxCoins = BigDecimal("1000000000000")

fun BigDecimal.toMoney(): Money = Money(setScale(Money.SCALE, RoundingMode.HALF_UP).unscaledValue().longValueExact())

fun Double.toMoney(): Money = BigDecimal.valueOf(this).toMoney()

fun Money.toDouble(): Double = BigDecimal.valueOf(cents, Money.SCALE).toDouble()

fun Money.toText(): String = BigDecimal.valueOf(cents, Money.SCALE).stripTrailingZeros().toPlainString()

fun String.toMoneyOrNull(): Money? {
    val coins = trim().replace(',', '.').toBigDecimalOrNull() ?: return null
    if (coins.signum() < 0 || coins > MaxCoins) return null
    return coins.toMoney()
}
