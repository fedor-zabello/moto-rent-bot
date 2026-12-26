package com.motorent.rental.service

import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.Instant
import java.time.LocalDate
import java.util.UUID

/**
 * Result of starting a booking operation.
 */
sealed interface BeginResult {
    /** The operation is fresh (or was FAILED and retried): proceed to book. */
    data class Proceed(val operation: BookingOperationEntity) : BeginResult

    /** The booking already succeeded: do not create it again. */
    data class AlreadyDone(val providerBookingId: String?) : BeginResult

    /** The booking is currently being processed: do not create it again. */
    data class InProgress(val operation: BookingOperationEntity) : BeginResult
}

/**
 * Idempotency guard for booking creation, backed by the `booking_operations`
 * table. The idempotency key is deterministic: telegramId:motocycleId:start:end.
 */
@Service
class BookingOperationService(
    private val repository: BookingOperationRepository,
) {

    fun idempotencyKey(telegramId: Long, motorcycleId: String, startDate: LocalDate, endDate: LocalDate): String =
        "$telegramId:$motorcycleId:$startDate:$endDate"

    @Transactional
    fun begin(telegramId: Long, motorcycleId: String, startDate: LocalDate, endDate: LocalDate): BeginResult =
        begin(idempotencyKey(telegramId, motorcycleId, startDate, endDate), telegramId)

    @Transactional
    fun begin(key: String, telegramId: Long): BeginResult {
        val inserted = repository.insertIfAbsent(
            UUID.randomUUID(),
            telegramId,
            key,
            BookingOperationStatus.IN_PROGRESS.name,
            Instant.now(),
        )
        val operation = repository.findByIdempotencyKey(key)
            ?: throw IllegalStateException("Booking operation was not persisted: $key")

        return when {
            inserted > 0 -> BeginResult.Proceed(operation)
            operation.status == BookingOperationStatus.DONE -> BeginResult.AlreadyDone(operation.providerBookingId)
            operation.status == BookingOperationStatus.FAILED -> {
                operation.status = BookingOperationStatus.IN_PROGRESS
                BeginResult.Proceed(repository.save(operation))
            }
            else -> BeginResult.InProgress(operation)
        }
    }

    @Transactional
    fun markDone(key: String, providerBookingId: String) {
        val operation = repository.findByIdempotencyKey(key) ?: return
        operation.status = BookingOperationStatus.DONE
        operation.providerBookingId = providerBookingId
        repository.save(operation)
    }

    @Transactional
    fun markFailed(key: String) {
        val operation = repository.findByIdempotencyKey(key) ?: return
        operation.status = BookingOperationStatus.FAILED
        repository.save(operation)
    }

    @Transactional
    fun cancel(key: String) {
        repository.deleteByIdempotencyKey(key)
    }
}
