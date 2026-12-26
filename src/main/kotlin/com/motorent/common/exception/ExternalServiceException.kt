package com.motorent.common.exception

class ExternalServiceException(
    message: String = "CRM is temporarily unavailable",
    cause: Throwable? = null,
) : CrmException(message, null, cause)
