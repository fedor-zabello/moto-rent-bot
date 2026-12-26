package com.motorent.rental.service

import com.motorent.common.exception.BookingConflictException
import com.motorent.crm.domain.RentalProvider
import com.motorent.crm.domain.model.Availability
import com.motorent.crm.domain.model.Booking
import com.motorent.crm.domain.model.Money
import com.motorent.crm.domain.model.Motorcycle
import com.motorent.crm.domain.model.NewBooking
import com.motorent.rental.config.RentalProperties
import org.springframework.stereotype.Service
import java.time.LocalDate

/**
 * Estimates the price and creates bookings through the [RentalProvider] port.
 */
@Service
class RentalBookingService(
    private val rentalProvider: RentalProvider,
    private val properties: RentalProperties,
) {

    fun estimate(motorcycle: Motorcycle, days: Long): Money = motorcycle.pricePerDay * days.toInt()

    fun availability(motorcycleId: String, startDate: LocalDate, endDate: LocalDate): Availability =
        rentalProvider.getAvailability(motorcycleId, startDate, endDate)

    /**
     * Creates a booking, rejecting a period that is no longer available. The
     * concrete pickup/return times come from [RentalProperties].
     */
    fun book(customerId: String, motorcycleId: String, startDate: LocalDate, endDate: LocalDate): Booking {
        if (!availability(motorcycleId, startDate, endDate).available) {
            throw BookingConflictException("Выбранные даты уже заняты")
        }
        return rentalProvider.createBooking(
            NewBooking(
                customerId = customerId,
                start = startDate.atTime(properties.pickupTime),
                end = endDate.atTime(properties.returnTime),
                itemIds = listOf(motorcycleId),
            )
        )
    }
}
