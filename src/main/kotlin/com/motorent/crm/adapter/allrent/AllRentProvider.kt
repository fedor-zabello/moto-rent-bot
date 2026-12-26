package com.motorent.crm.adapter.allrent

import com.motorent.crm.domain.RentalProvider
import com.motorent.crm.domain.model.Availability
import com.motorent.crm.domain.model.Booking
import com.motorent.crm.domain.model.Customer
import com.motorent.crm.domain.model.Motorcycle
import com.motorent.crm.domain.model.NewBooking
import com.motorent.crm.domain.model.NewCustomer
import com.motorent.rental.config.RentalProperties
import java.time.LocalDate

/**
 * AllRent implementation of the [RentalProvider] port. Contains all
 * AllRent-specific knowledge (URLs, request mapping, DTO conversion).
 */
class AllRentProvider(
    private val client: AllRentClient,
    private val rentalProperties: RentalProperties,
) : RentalProvider {

    override fun getMotorcycles(): List<Motorcycle> =
        client.getInventory("available").map { AllRentMapper.toMotorcycle(it) }

    override fun getMotorcycle(id: String): Motorcycle? =
        client.getInventoryItem(id)?.let { AllRentMapper.toMotorcycle(it) }

    override fun getAvailability(motorcycleId: String, startDate: LocalDate, endDate: LocalDate): Availability {
        val start = startDate.atTime(rentalProperties.pickupTime)
        val end = endDate.atTime(rentalProperties.returnTime)
        val dto = client.getAvailability(motorcycleId, start.toString(), end.toString())
        return AllRentMapper.toAvailability(dto, motorcycleId)
    }

    override fun findCustomerByPhone(phone: String): Customer? =
        client.findCustomersByPhone(phone).firstOrNull()?.let { AllRentMapper.toCustomer(it) }

    override fun createCustomer(customer: NewCustomer): Customer =
        AllRentMapper.toCustomer(client.createCustomer(AllRentMapper.toCreateCustomerRequest(customer)))

    override fun createBooking(booking: NewBooking): Booking =
        AllRentMapper.toBooking(client.createRent(AllRentMapper.toCreateRentRequest(booking)))
}
