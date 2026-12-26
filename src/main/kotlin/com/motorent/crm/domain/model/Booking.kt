package com.motorent.crm.domain.model

import java.time.LocalDateTime

data class Booking(
    val id: String,
    val number: String,
    val customerId: String,
    val start: LocalDateTime,
    val end: LocalDateTime,
    val totalPrice: Money,
    val status: String,
    val paymentStatus: String,
)
