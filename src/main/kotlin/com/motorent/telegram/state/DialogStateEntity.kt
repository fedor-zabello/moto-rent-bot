package com.motorent.telegram.state

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.Id
import jakarta.persistence.Table
import org.hibernate.annotations.JdbcTypeCode
import org.hibernate.type.SqlTypes
import java.time.Instant

@Entity
@Table(name = "dialog_states")
class DialogStateEntity(
    @Id
    @Column(name = "telegram_id", nullable = false, updatable = false)
    var telegramId: Long = 0,

    @Column(name = "state", nullable = false, length = 64)
    var state: String = DialogState.MAIN_MENU.name,

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "context", columnDefinition = "jsonb")
    var context: String? = null,

    @Column(name = "updated_at", nullable = false)
    var updatedAt: Instant = Instant.now(),
)
