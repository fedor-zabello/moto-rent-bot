package com.motorent.crm.adapter.allrent

import com.motorent.crm.adapter.allrent.dto.AvailabilityDto
import com.motorent.crm.adapter.allrent.dto.InventoryItemDto
import com.motorent.crm.adapter.allrent.dto.RentDto
import com.motorent.crm.domain.model.MotorcycleStatus
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import java.math.BigDecimal

class AllRentMapperTest {

    @Test
    fun `maps inventory dto to motorcycle with decimal price`() {
        val dto = InventoryItemDto(
            id = "42",
            name = "Yamaha R1",
            description = "Sport bike",
            pricePerDay = "8000.00",
            currency = "RUB",
            status = "available",
            specs = mapOf("engine" to "998cc"),
        )

        val motorcycle = AllRentMapper.toMotorcycle(dto)

        assertThat(motorcycle.id).isEqualTo("42")
        assertThat(motorcycle.pricePerDay.amount).isEqualByComparingTo(BigDecimal("8000.00"))
        assertThat(motorcycle.status).isEqualTo(MotorcycleStatus.AVAILABLE)
        assertThat(motorcycle.specs["engine"]).isEqualTo("998cc")
    }

    @Test
    fun `maps rent dto to booking`() {
        val dto = RentDto(
            id = "100",
            number = "A-81",
            customerId = "7",
            start = "2027-01-10T10:00:00",
            end = "2027-01-13T10:00:00",
            totalPrice = "24000.00",
            currency = "RUB",
            status = "active",
            paymentStatus = "pending",
        )

        val booking = AllRentMapper.toBooking(dto)

        assertThat(booking.number).isEqualTo("A-81")
        assertThat(booking.totalPrice.amount).isEqualByComparingTo(BigDecimal("24000.00"))
        assertThat(booking.paymentStatus).isEqualTo("pending")
    }

    @Test
    fun `maps availability dto`() {
        val dto = AvailabilityDto(available = true, itemId = "42")

        val availability = AllRentMapper.toAvailability(dto, "42")

        assertThat(availability.available).isTrue()
        assertThat(availability.motorcycleId).isEqualTo("42")
    }
}
