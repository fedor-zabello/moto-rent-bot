package com.motorent.crm.domain.model

import java.time.LocalDateTime

data class NewBooking(
    val customerId: String,
    val start: LocalDateTime,
    val end: LocalDateTime,
    val itemIds: List<String>,
)
