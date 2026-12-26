package com.motorent.crm.adapter.allrent

import com.motorent.common.exception.BookingConflictException
import com.motorent.common.exception.CrmAuthException
import com.motorent.common.exception.CrmConflictException
import com.motorent.common.exception.CrmException
import com.motorent.common.exception.ExternalServiceException
import com.motorent.common.exception.NotFoundException
import com.motorent.common.exception.RateLimitException
import com.motorent.common.exception.ValidationException
import org.springframework.http.HttpStatus

/**
 * Translates AllRent error codes and HTTP statuses into the common exception
 * model. Telegram/business layers never see these codes directly.
 */
object AllRentErrorMapper {

    fun map(statusCode: Int, errorCode: String?, retryAfterSeconds: Long?): CrmException {
        val code = errorCode?.uppercase()
        return when {
            statusCode == HttpStatus.UNAUTHORIZED.value() || statusCode == HttpStatus.FORBIDDEN.value() ->
                CrmAuthException("CRM authentication failed", code)

            statusCode == HttpStatus.NOT_FOUND.value() ->
                NotFoundException("Requested object not found", code)

            statusCode == HttpStatus.TOO_MANY_REQUESTS.value() ->
                RateLimitException("CRM rate limit exceeded", retryAfterSeconds)

            statusCode >= 500 ->
                ExternalServiceException("CRM is temporarily unavailable (HTTP $statusCode)")

            code != null -> mapByCode(code, retryAfterSeconds)

            else -> ExternalServiceException("Unexpected CRM error (HTTP $statusCode)")
        }
    }

    private fun mapByCode(code: String, retryAfterSeconds: Long?): CrmException = when (code) {
        "TOKEN_MISSING", "TOKEN_NOT_FOUND", "TOKEN_EXPIRED", "TOKEN_USER_INACTIVE", "ACCESS_DENIED" ->
            CrmAuthException("CRM authentication failed", code)

        "NOT_FOUND" -> NotFoundException("Requested object not found", code)
        "INVENTORY_BUSY" -> BookingConflictException("Selected dates are no longer available", code)
        "CONFLICT" -> CrmConflictException("Conflict with the current CRM state", code)
        "VALIDATION_FAILED" -> ValidationException("Request validation failed", code)
        "RATE_LIMITED" -> RateLimitException("CRM rate limit exceeded", retryAfterSeconds)

        else -> ExternalServiceException("Unexpected CRM error code: $code")
    }
}
