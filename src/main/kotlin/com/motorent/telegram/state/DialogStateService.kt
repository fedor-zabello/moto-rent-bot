package com.motorent.telegram.state

import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.Instant

@Service
class DialogStateService(
    private val repository: DialogStateRepository,
    private val properties: DialogStateProperties,
) {

    @Transactional(readOnly = true)
    fun get(telegramId: Long): DialogStateEntity? = repository.findById(telegramId).orElse(null)

    fun getState(telegramId: Long): DialogState {
        val raw = get(telegramId)?.state ?: return DialogState.MAIN_MENU
        return runCatching { DialogState.valueOf(raw) }.getOrDefault(DialogState.MAIN_MENU)
    }

    @Transactional
    fun set(telegramId: Long, state: DialogState, context: String? = null): DialogStateEntity {
        val entity = repository.findById(telegramId).orElseGet { DialogStateEntity(telegramId = telegramId) }
        entity.state = state.name
        entity.context = context
        entity.updatedAt = Instant.now()
        return repository.save(entity)
    }

    @Transactional
    fun reset(telegramId: Long): DialogStateEntity = set(telegramId, DialogState.MAIN_MENU, null)

    @Transactional
    fun cleanupExpired(now: Instant = Instant.now()): Int {
        val cutoff = now.minus(properties.ttl)
        return repository.deleteExpired(cutoff)
    }
}
