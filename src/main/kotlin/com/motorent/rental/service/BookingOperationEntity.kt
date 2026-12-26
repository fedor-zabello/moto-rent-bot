package com.motorent.rental.service

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.EnumType
import jakarta.persistence.Enumerated
import jakarta.persistence.Id
import jakarta.persistence.Table
import java.time.Instant
import java.util.UUID

enum class BookingOperationStatus {
    IN_PROGRESS,
    DONE,
    FAILED,
}

/**
 * Tracks a booking attempt so that a confirmation pressed more than once (or
 * the same dates booked twice) creates exactly one CRM booking. The CRM has no
 * idempotency key, so this is implemented in our own database.
 */
@Entity
@Table(name = "booking_operations")
class BookingOperationEntity(
    @Id
    @Column(name = "id", nullable = false, updatable = false)
    var id: UUID = UUID.randomUUID(),

    @Column(name = "telegram_id", nullable = false)
    var telegramId: Long = 0,

    @Column(name = "idempotency_key", nullable = false, unique = true, updatable = false, length = 255)
    var idempotencyKey: String = "",

    @Column(name = "provider_booking_id", length = 255)
    var providerBookingId: String? = null,

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 32)
    var status: BookingOperationStatus = BookingOperationStatus.IN_PROGRESS,

    @Column(name = "created_at", nullable = false, updatable = false)
    var createdAt: Instant = Instant.now(),
)
