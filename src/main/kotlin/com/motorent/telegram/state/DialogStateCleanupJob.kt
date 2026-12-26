package com.motorent.telegram.state

import org.slf4j.LoggerFactory
import org.springframework.scheduling.annotation.Scheduled
import org.springframework.stereotype.Component

@Component
class DialogStateCleanupJob(
    private val dialogStateService: DialogStateService,
) {

    private val log = LoggerFactory.getLogger(DialogStateCleanupJob::class.java)

    @Scheduled(fixedDelayString = "\${application.dialog-state.cleanup-interval-ms:3600000}")
    fun cleanupExpiredStates() {
        val deleted = dialogStateService.cleanupExpired()
        if (deleted > 0) {
            log.info("Cleaned up {} expired dialog states", deleted)
        }
    }
}
