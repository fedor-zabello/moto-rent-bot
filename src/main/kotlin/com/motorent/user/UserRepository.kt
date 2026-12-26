package com.motorent.user

import org.springframework.data.jpa.repository.JpaRepository
import java.util.UUID

interface UserRepository : JpaRepository<UserEntity, UUID> {

    fun findByTelegramId(telegramId: Long): UserEntity?
}
