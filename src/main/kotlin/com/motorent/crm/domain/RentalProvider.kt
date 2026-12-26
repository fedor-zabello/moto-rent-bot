package com.motorent.crm.domain

import com.motorent.crm.domain.model.Availability
import com.motorent.crm.domain.model.Booking
import com.motorent.crm.domain.model.Customer
import com.motorent.crm.domain.model.Motorcycle
import com.motorent.crm.domain.model.NewBooking
import com.motorent.crm.domain.model.NewCustomer
import java.time.LocalDate

/**
 * The application port for rental operations. Business layers depend only on
 * this interface and the domain models; concrete CRM adapters implement it.
 */
interface RentalProvider {

    fun getMotorcycles(): List<Motorcycle>

    fun getMotorcycle(id: String): Motorcycle?

    fun getAvailability(
        motorcycleId: String,
        startDate: LocalDate,
        endDate: LocalDate,
    ): Availability

    fun findCustomerByPhone(phone: String): Customer?

    fun createCustomer(customer: NewCustomer): Customer

    fun createBooking(booking: NewBooking): Booking
}
