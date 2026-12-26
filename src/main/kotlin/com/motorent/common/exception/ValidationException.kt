package com.motorent.common.exception

class ValidationException(
    message: String = "Request validation failed",
    code: String? = "VALIDATION_FAILED",
) : CrmException(message, code)
