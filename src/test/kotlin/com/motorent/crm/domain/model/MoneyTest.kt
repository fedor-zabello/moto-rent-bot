package com.motorent.crm.domain.model

import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import java.math.BigDecimal

class MoneyTest {

    @Test
    fun `multiplying by nights preserves kopecks`() {
        val daily = Money.of("500.00")
        val total = daily * 3
        assertThat(total).isEqualTo(Money.of("1500.00"))
    }

    @Test
    fun `adding decimals does not lose precision`() {
        val sum = Money.of("0.10") + Money.of("0.20")
        assertThat(sum).isEqualTo(Money.of("0.30"))
    }

    @Test
    fun `parse from string keeps the exact value`() {
        assertThat(Money.of("999.99").amount).isEqualByComparingTo(BigDecimal("999.99"))
    }

    @Test
    fun `multiplying by big decimal preserves kopecks`() {
        val total = Money.of("1250.50") * BigDecimal("2")
        assertThat(total).isEqualTo(Money.of("2501.00"))
    }
}
