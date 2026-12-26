package com.motorent.common.exception

class NotFoundException(
    message: String = "Requested object not found",
    code: String? = "NOT_FOUND",
) : CrmException(message, code)
