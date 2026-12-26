package com.motorent.crm.adapter.mock

import com.motorent.crm.domain.RentalProvider
import com.motorent.crm.domain.model.Availability
import com.motorent.crm.domain.model.Booking
import com.motorent.crm.domain.model.Customer
import com.motorent.crm.domain.model.Money
import com.motorent.crm.domain.model.Motorcycle
import com.motorent.crm.domain.model.MotorcycleStatus
import com.motorent.crm.domain.model.NewBooking
import com.motorent.crm.domain.model.NewCustomer
import java.math.BigDecimal
import java.time.LocalDate
import java.time.temporal.ChronoUnit
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicInteger

/**
 * In-memory implementation of [RentalProvider] for local development and
 * testing without a real CRM. Operates directly on domain models (no DTOs)
 * and keeps customers and bookings only for the lifetime of the process.
 */
class MockRentalProvider : RentalProvider {

    private val motorcycles: List<Motorcycle> = listOf(
        Motorcycle(
            id = "m1",
            name = "Yamaha MT-07",
            description = "Лёгкий нейкед для города",
            pricePerDay = Money.of("4500.00"),
            specs = mapOf("engine" to "689 см³", "power" to "73 л.с.", "weight" to "184 кг"),
            status = MotorcycleStatus.AVAILABLE,
        ),
        Motorcycle(
            id = "m2",
            name = "Honda CB650R",
            description = "Классический нейкед",
            pricePerDay = Money.of("5000.00"),
            specs = mapOf("engine" to "649 см³", "power" to "95 л.с.", "weight" to "202 кг"),
            status = MotorcycleStatus.AVAILABLE,
        ),
        Motorcycle(
            id = "m3",
            name = "Kawasaki Z900",
            description = "Мощный стритфайте",
            pricePerDay = Money.of("5500.00"),
            specs = mapOf("engine" to "948 см³", "power" to "125 л.с.", "weight" to "210 кг"),
            status = MotorcycleStatus.AVAILABLE,
        ),
        Motorcycle(
            id = "m4",
            name = "BMW F 850 GS",
            description = "Туристический эндуро",
            pricePerDay = Money.of("7000.00"),
            specs = mapOf("engine" to "853 см³", "power" to "95 л.с.", "weight" to "229 кг"),
            status = MotorcycleStatus.AVAILABLE,
        ),
    )

    private val customers = ConcurrentHashMap<String, Customer>()
    private val bookings = ConcurrentHashMap<String, Booking>()

    private val customerCounter = AtomicInteger(0)
    private val bookingCounter = AtomicInteger(0)

    override fun getMotorcycles(): List<Motorcycle> = motorcycles

    override fun getMotorcycle(id: String): Motorcycle? =
        motorcycles.find { it.id == id }

    override fun getAvailability(
        motorcycleId: String,
        startDate: LocalDate,
        endDate: LocalDate,
    ): Availability = Availability(motorcycleId = motorcycleId, available = true)

    override fun findCustomerByPhone(phone: String): Customer? =
        customers.values.find { it.phone == phone }

    override fun createCustomer(customer: NewCustomer): Customer {
        val id = "c${customerCounter.incrementAndGet()}"
        val created = Customer(
            id = id,
            firstName = customer.firstName,
            lastName = customer.lastName,
            phone = customer.phone,
        )
        customers[id] = created
        return created
    }

    override fun createBooking(booking: NewBooking): Booking {
        val days = ChronoUnit.DAYS
            .between(booking.start.toLocalDate(), booking.end.toLocalDate())
            .toInt()
        val totalPrice = booking.itemIds
            .mapNotNull { id -> getMotorcycle(id) }
            .fold(Money(BigDecimal.ZERO)) { total, motorcycle ->
                total + motorcycle.pricePerDay * days
            }
        val number = "b${bookingCounter.incrementAndGet()}"
        val created = Booking(
            id = number,
            number = number,
            customerId = booking.customerId,
            start = booking.start,
            end = booking.end,
            totalPrice = totalPrice,
            status = STATUS_ACTIVE,
            paymentStatus = PAYMENT_STATUS_NOT_PAID,
        )
        bookings[number] = created
        return created
    }

    private companion object {
        const val STATUS_ACTIVE = "active"
        const val PAYMENT_STATUS_NOT_PAID = "не оплачено"
    }
}
