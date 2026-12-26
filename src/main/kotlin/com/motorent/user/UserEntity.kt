package com.motorent.user

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.Id
import jakarta.persistence.Table
import java.time.Instant
import java.util.UUID

/**
 * Persisted link between a Telegram user and a CRM customer.
 */
@Entity
@Table(name = "users")
class UserEntity(
    @Id
    @Column(name = "id", nullable = false, updatable = false)
    var id: UUID = UUID.randomUUID(),

    @Column(name = "telegram_id", nullable = false, unique = true, updatable = false)
    var telegramId: Long = 0,

    @Column(name = "crm_customer_id", length = 255)
    var crmCustomerId: String? = null,

    @Column(name = "phone", length = 64)
    var phone: String? = null,

    @Column(name = "created_at", nullable = false, updatable = false)
    var createdAt: Instant = Instant.now(),

    @Column(name = "updated_at", nullable = false)
    var updatedAt: Instant = Instant.now(),
)
