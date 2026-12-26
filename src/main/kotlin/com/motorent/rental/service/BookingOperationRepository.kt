package com.motorent.rental.service

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Modifying
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import java.time.Instant
import java.util.UUID

interface BookingOperationRepository : JpaRepository<BookingOperationEntity, UUID> {

    fun findByIdempotencyKey(idempotencyKey: String): BookingOperationEntity?

    /**
     * Inserts a fresh IN_PROGRESS operation, doing nothing when a row with the
     * same idempotency key already exists (including a concurrent insert).
     */
    @Modifying
    @Query(
        value = """
            INSERT INTO booking_operations (id, telegram_id, idempotency_key, status, created_at)
            VALUES (:id, :telegramId, :key, :status, :createdAt)
            ON CONFLICT (idempotency_key) DO NOTHING
        """,
        nativeQuery = true,
    )
    fun insertIfAbsent(
        @Param("id") id: UUID,
        @Param("telegramId") telegramId: Long,
        @Param("key") key: String,
        @Param("status") status: String,
        @Param("createdAt") createdAt: Instant,
    ): Int

    @Modifying
    @Query("delete from BookingOperationEntity e where e.idempotencyKey = :key")
    fun deleteByIdempotencyKey(@Param("key") key: String): Int
}
