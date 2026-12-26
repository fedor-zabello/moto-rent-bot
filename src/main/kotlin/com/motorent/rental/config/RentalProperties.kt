package com.motorent.rental.config

import org.springframework.boot.context.properties.ConfigurationProperties
import java.time.LocalTime

@ConfigurationProperties(prefix = "application.rental")
data class RentalProperties(
    val pickupTime: LocalTime = LocalTime.of(10, 0),
    val returnTime: LocalTime = LocalTime.of(10, 0),
    val pageSize: Int = 6,
)
