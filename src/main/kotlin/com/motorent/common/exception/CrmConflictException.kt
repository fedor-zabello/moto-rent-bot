package com.motorent.common.exception

class CrmConflictException(
    message: String = "Conflict with the current CRM state",
    code: String? = "CONFLICT",
) : CrmException(message, code)
