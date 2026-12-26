package com.motorent.rental.service

import com.motorent.common.exception.BookingConflictException
import com.motorent.crm.domain.RentalProvider
import com.motorent.crm.domain.model.Availability
import com.motorent.crm.domain.model.Booking
import com.motorent.crm.domain.model.Money
import com.motorent.crm.domain.model.Motorcycle
import com.motorent.rental.config.RentalProperties
import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.api.Assertions.assertThatThrownBy
import org.junit.jupiter.api.Test
import org.mockito.kotlin.any
import org.mockito.kotlin.mock
import org.mockito.kotlin.never
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever
import java.time.LocalDate
import java.time.LocalDateTime

class RentalBookingServiceTest {

    private val start = LocalDate.of(2027, 1, 10)
    private val end = LocalDate.of(2027, 1, 13)

    @Test
    fun `occupied period is rejected`() {
        val provider = mock<RentalProvider>()
        val service = RentalBookingService(provider, RentalProperties())
        whenever(provider.getAvailability("m1", start, end))
            .thenReturn(Availability(motorcycleId = "m1", available = false))

        assertThatThrownBy { service.book("c1", "m1", start, end) }
            .isInstanceOf(BookingConflictException::class.java)

        verify(provider, never()).createBooking(any())
    }

    @Test
    fun `available period creates booking with number and total`() {
        val provider = mock<RentalProvider>()
        val service = RentalBookingService(provider, RentalProperties())
        whenever(provider.getAvailability(any(), any(), any()))
            .thenReturn(Availability(motorcycleId = "m1", available = true))
        val booking = Booking(
            id = "r1",
            number = "B-100",
            customerId = "c1",
            start = LocalDateTime.of(2027, 1, 10, 10, 0),
            end = LocalDateTime.of(2027, 1, 13, 10, 0),
            totalPrice = Money.of("12000.00"),
            status = "active",
            paymentStatus = "not_paid",
        )
        whenever(provider.createBooking(any())).thenReturn(booking)

        val result = service.book("c1", "m1", start, end)

        assertThat(result.number).isEqualTo("B-100")
        assertThat(result.totalPrice.toPlainString()).isEqualTo("12000.00")
    }

    @Test
    fun `estimate multiplies price by days`() {
        val provider = mock<RentalProvider>()
        val service = RentalBookingService(provider, RentalProperties())
        val motorcycle = Motorcycle(id = "m1", name = "Bike", pricePerDay = Money.of("4500.00"))

        assertThat(service.estimate(motorcycle, 3).toPlainString()).isEqualTo("13500.00")
    }
}
