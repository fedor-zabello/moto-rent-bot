package com.motorent.crm.domain.model

enum class MotorcycleStatus {
    AVAILABLE,
    UNAVAILABLE,
    UNKNOWN,
}

data class Motorcycle(
    val id: String,
    val name: String,
    val description: String? = null,
    val pricePerDay: Money,
    val specs: Map<String, String> = emptyMap(),
    val status: MotorcycleStatus = MotorcycleStatus.UNKNOWN,
)
