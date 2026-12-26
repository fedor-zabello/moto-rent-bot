package com.motorent.app.config

import org.springframework.beans.factory.annotation.Value
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import java.time.Clock
import java.time.ZoneId

/**
 * Application-wide [Clock], honoring `application.timezone` when set and
 * falling back to the system default zone.
 */
@Configuration
class ClockConfig {

    @Bean
    fun clock(@Value("\${application.timezone:}") timezone: String): Clock {
        val zoneId = timezone
            .takeIf { it.isNotBlank() }
            ?.let { runCatching { ZoneId.of(it) }.getOrNull() }
            ?: ZoneId.systemDefault()
        return Clock.system(zoneId)
    }
}
