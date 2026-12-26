package com.motorent.rental.context

import java.time.LocalDate

/**
 * Serializable rental dialog context, stored as JSON in `dialog_states.context`.
 */
data class RentalContext(
    val motorcycleId: String? = null,
    val startDate: LocalDate? = null,
    val endDate: LocalDate? = null,
    val customerId: String? = null,
    val idempotencyKey: String? = null,
)
