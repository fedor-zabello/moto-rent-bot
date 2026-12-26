package com.motorent.common.exception

class RateLimitException(
    message: String = "CRM rate limit exceeded",
    val retryAfterSeconds: Long? = null,
) : CrmException(message, "RATE_LIMITED")
