package com.motorent.common.exception

class CrmAuthException(
    message: String = "CRM authentication failed",
    code: String? = null,
) : CrmException(message, code)
