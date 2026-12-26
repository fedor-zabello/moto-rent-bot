package com.motorent.crm.adapter.mock

import com.motorent.crm.domain.model.NewBooking
import com.motorent.crm.domain.model.NewCustomer
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import java.time.LocalDate
import java.time.LocalDateTime

class MockRentalProviderTest {

    private val provider = MockRentalProvider()

    @Test
    fun `get motorcycles returns the fixed catalog`() {
        val motorcycles = provider.getMotorcycles()

        assertThat(motorcycles).hasSize(4)
        assertThat(motorcycles.map { it.id }).containsExactly("m1", "m2", "m3", "m4")
        assertThat(motorcycles).allSatisfy { motorcycle ->
            assertThat(motorcycle.name).isNotBlank
            assertThat(motorcycle.pricePerDay.amount).isPositive
            assertThat(motorcycle.specs).isNotEmpty
        }
    }

    @Test
    fun `get motorcycle by id finds the motorcycle`() {
        val motorcycle = provider.getMotorcycle("m2")

        assertThat(motorcycle).isNotNull
        assertThat(motorcycle!!.name).isEqualTo("Honda CB650R")
    }

    @Test
    fun `get motorcycle by unknown id returns null`() {
        assertThat(provider.getMotorcycle("unknown")).isNull()
    }

    @Test
    fun `get availability reports any period as available`() {
        val availability = provider.getAvailability(
            "m1",
            LocalDate.of(2027, 1, 10),
            LocalDate.of(2027, 1, 13),
        )

        assertThat(availability.motorcycleId).isEqualTo("m1")
        assertThat(availability.available).isTrue()
    }

    @Test
    fun `find customer by phone returns existing customer`() {
        val created = provider.createCustomer(NewCustomer("Иван", "Иванов", "79991234567"))

        val found = provider.findCustomerByPhone("79991234567")

        assertThat(found).isEqualTo(created)
    }

    @Test
    fun `find customer by unknown phone returns null`() {
        assertThat(provider.findCustomerByPhone("79990000000")).isNull()
    }

    @Test
    fun `create customer generates ids and can be found by phone`() {
        val first = provider.createCustomer(NewCustomer("Иван", "Иванов", "79991234567"))
        val second = provider.createCustomer(NewCustomer("Пётр", "Петров", "79997654321"))

        assertThat(first.id).isEqualTo("c1")
        assertThat(second.id).isEqualTo("c2")
        assertThat(provider.findCustomerByPhone("79991234567")).isEqualTo(first)
        assertThat(provider.findCustomerByPhone("79997654321")).isEqualTo(second)
    }

    @Test
    fun `create booking computes total price from catalog and marks it not paid`() {
        val booking = provider.createBooking(
            NewBooking(
                customerId = "c1",
                start = LocalDateTime.of(2027, 1, 10, 10, 0),
                end = LocalDateTime.of(2027, 1, 13, 10, 0),
                itemIds = listOf("m1", "m2"),
            )
        )

        // m1 (4500.00) + m2 (5000.00) = 9500.00 per day, 3 days -> 28500.00
        assertThat(booking.totalPrice.toPlainString()).isEqualTo("28500.00")
        assertThat(booking.paymentStatus).isEqualTo("не оплачено")
        assertThat(booking.number).isEqualTo("b1")
        assertThat(booking.id).isEqualTo("b1")
        assertThat(booking.customerId).isEqualTo("c1")
    }

    @Test
    fun `create booking generates sequential numbers`() {
        val first = provider.createBooking(
            NewBooking("c1", LocalDateTime.of(2027, 1, 10, 10, 0), LocalDateTime.of(2027, 1, 11, 10, 0), listOf("m1"))
        )
        val second = provider.createBooking(
            NewBooking("c1", LocalDateTime.of(2027, 1, 11, 10, 0), LocalDateTime.of(2027, 1, 12, 10, 0), listOf("m1"))
        )

        assertThat(first.number).isEqualTo("b1")
        assertThat(second.number).isEqualTo("b2")
    }
}
