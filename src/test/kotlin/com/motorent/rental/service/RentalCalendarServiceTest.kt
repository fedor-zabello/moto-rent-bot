package com.motorent.rental.service

import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import java.time.Clock
import java.time.Instant
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneOffset

class RentalCalendarServiceTest {

    private val clock = Clock.fixed(Instant.parse("2027-01-15T10:00:00Z"), ZoneOffset.UTC)
    private val service = RentalCalendarService(clock)

    @Test
    fun `past dates are unavailable`() {
        assertThat(service.isPast(LocalDate.of(2027, 1, 14))).isTrue()
        assertThat(service.isPast(LocalDate.of(2027, 1, 15))).isFalse()
        assertThat(service.isPast(LocalDate.of(2027, 1, 16))).isFalse()
    }

    @Test
    fun `month switching is correct`() {
        assertThat(service.shiftMonth(YearMonth.of(2027, 1), 1)).isEqualTo(YearMonth.of(2027, 2))
        assertThat(service.shiftMonth(YearMonth.of(2027, 1), -1)).isEqualTo(YearMonth.of(2026, 12))
    }

    @Test
    fun `days between is half-open`() {
        assertThat(service.daysBetween(LocalDate.of(2027, 1, 10), LocalDate.of(2027, 1, 13))).isEqualTo(3)
    }
}
