package com.motorent.crm.domain.model

import java.math.BigDecimal

/**
 * Monetary value. Amounts are kept as [BigDecimal] so that kopecks are never
 * lost to floating-point arithmetic. Currency defaults to RUB (single currency
 * for the MVP).
 */
data class Money(
    val amount: BigDecimal,
    val currency: String = "RUB",
) {
    companion object {
        const val RUB: String = "RUB"

        fun of(amount: String, currency: String = RUB): Money = Money(BigDecimal(amount), currency)

        fun of(amount: BigDecimal, currency: String = RUB): Money = Money(amount, currency)
    }

    init {
        require(amount >= BigDecimal.ZERO) { "Money amount must not be negative" }
    }

    operator fun plus(other: Money): Money {
        require(currency == other.currency) { "Cannot add different currencies: $currency and ${other.currency}" }
        return Money(amount.add(other.amount), currency)
    }

    operator fun times(multiplier: Int): Money = times(BigDecimal(multiplier))

    operator fun times(multiplier: BigDecimal): Money = Money(amount.multiply(multiplier), currency)

    fun toPlainString(): String = amount.toPlainString()
}
