package ru.astrainteractive.astraorders.data.dao.order.util

import ru.astrainteractive.astraorders.data.dao.order.model.Money
import java.math.BigDecimal
import java.math.RoundingMode

private const val MONEY_SCALE = 2

private val MaxCoins = BigDecimal("1000000000000")

fun BigDecimal.toMoney(): Money = Money(setScale(MONEY_SCALE, RoundingMode.HALF_UP).unscaledValue().longValueExact())

fun Double.toMoney(): Money = BigDecimal.valueOf(this).toMoney()

fun Money.toDouble(): Double = BigDecimal.valueOf(cents, MONEY_SCALE).toDouble()

fun Money.toText(): String = BigDecimal.valueOf(cents, MONEY_SCALE).stripTrailingZeros().toPlainString()

fun parseMoney(raw: String): Money? {
    val coins = raw.trim().replace(',', '.').toBigDecimalOrNull() ?: return null
    if (coins.signum() < 0 || coins > MaxCoins) return null
    return coins.toMoney()
}
