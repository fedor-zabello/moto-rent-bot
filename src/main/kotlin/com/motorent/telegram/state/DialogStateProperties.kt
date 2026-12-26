package com.motorent.telegram.state

import org.springframework.boot.context.properties.ConfigurationProperties
import java.time.Duration

@ConfigurationProperties(prefix = "application.dialog-state")
data class DialogStateProperties(
    val ttl: Duration = Duration.ofHours(24),
)
