package com.motorent.crm.domain.model

import java.time.LocalDateTime

data class Availability(
    val motorcycleId: String,
    val available: Boolean,
    val start: LocalDateTime? = null,
    val end: LocalDateTime? = null,
)
