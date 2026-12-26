package com.motorent.rental.service

import com.motorent.crm.domain.RentalProvider
import com.motorent.crm.domain.model.Motorcycle

/**
 * Minimal business service that depends only on the [RentalProvider] port.
 * The full rental scenario (calendar, date selection, booking flow) belongs to
 * a separate change; this service establishes the port-driven pattern.
 */
class RentalCatalogService(
    private val rentalProvider: RentalProvider,
) {

    fun getAvailableMotorcycles(): List<Motorcycle> = rentalProvider.getMotorcycles()
}
