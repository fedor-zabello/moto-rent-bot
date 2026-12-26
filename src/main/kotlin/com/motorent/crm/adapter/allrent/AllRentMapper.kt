package com.motorent.crm.adapter.allrent

import com.motorent.crm.adapter.allrent.dto.AvailabilityDto
import com.motorent.crm.adapter.allrent.dto.CreateCustomerRequest
import com.motorent.crm.adapter.allrent.dto.CreateRentRequest
import com.motorent.crm.adapter.allrent.dto.CustomerDto
import com.motorent.crm.adapter.allrent.dto.InventoryItemDto
import com.motorent.crm.adapter.allrent.dto.RentDto
import com.motorent.crm.domain.model.Availability
import com.motorent.crm.domain.model.Booking
import com.motorent.crm.domain.model.Customer
import com.motorent.crm.domain.model.Money
import com.motorent.crm.domain.model.Motorcycle
import com.motorent.crm.domain.model.MotorcycleStatus
import com.motorent.crm.domain.model.NewBooking
import com.motorent.crm.domain.model.NewCustomer
import java.math.BigDecimal
import java.time.LocalDateTime

/**
 * Converts AllRent DTOs to domain models and back. This is the only place in
 * the codebase that knows AllRent field names (snake_case, money as strings).
 */
object AllRentMapper {

    private const val DEFAULT_CURRENCY = "RUB"

    fun toMotorcycle(dto: InventoryItemDto): Motorcycle = Motorcycle(
        id = dto.id,
        name = dto.name,
        description = dto.description,
        pricePerDay = money(dto.pricePerDay, dto.currency),
        specs = (dto.specs ?: emptyMap()).mapValues { it.value?.toString() ?: "" },
        status = toMotorcycleStatus(dto.status),
    )

    fun toAvailability(dto: AvailabilityDto, motorcycleId: String): Availability = Availability(
        motorcycleId = dto.itemId ?: motorcycleId,
        available = dto.available,
        start = dto.start?.let { parseDateTime(it) },
        end = dto.end?.let { parseDateTime(it) },
    )

    fun toCustomer(dto: CustomerDto): Customer = Customer(
        id = dto.id,
        firstName = dto.firstName ?: "",
        lastName = dto.lastName ?: "",
        phone = dto.phone ?: "",
    )

    fun toCreateCustomerRequest(customer: NewCustomer): CreateCustomerRequest = CreateCustomerRequest(
        lastName = customer.lastName,
        firstName = customer.firstName,
        phone = customer.phone,
    )

    fun toCreateRentRequest(booking: NewBooking): CreateRentRequest = CreateRentRequest(
        customerId = booking.customerId,
        start = booking.start.toString(),
        end = booking.end.toString(),
        items = booking.itemIds,
    )

    fun toBooking(dto: RentDto): Booking = Booking(
        id = dto.id,
        number = dto.number ?: dto.id,
        customerId = dto.customerId ?: "",
        start = dto.start?.let { parseDateTime(it) } ?: LocalDateTime.MIN,
        end = dto.end?.let { parseDateTime(it) } ?: LocalDateTime.MIN,
        totalPrice = money(dto.totalPrice, dto.currency),
        status = dto.status ?: "",
        paymentStatus = dto.paymentStatus ?: "",
    )

    private fun money(value: String?, currency: String?): Money =
        Money.of(value?.let { BigDecimal(it) } ?: BigDecimal.ZERO, currency ?: DEFAULT_CURRENCY)

    private fun parseDateTime(value: String): LocalDateTime = LocalDateTime.parse(value)

    private fun toMotorcycleStatus(status: String?): MotorcycleStatus = when (status?.lowercase()) {
        "available" -> MotorcycleStatus.AVAILABLE
        "unavailable", "busy", "rented" -> MotorcycleStatus.UNAVAILABLE
        else -> MotorcycleStatus.UNKNOWN
    }
}
