package com.motorent.common.exception

/**
 * Base class for the application-wide CRM error model.
 *
 * Business and Telegram layers depend only on this hierarchy and never on
 * HTTP statuses or provider-specific error codes. Concrete CRM adapters
 * translate their own errors into these exceptions.
 */
open class CrmException(
    message: String,
    val code: String? = null,
    cause: Throwable? = null,
) : RuntimeException(message, cause)
