package com.motorent.common.exception

class BookingConflictException(
    message: String = "Selected dates are no longer available",
    code: String? = "INVENTORY_BUSY",
) : CrmException(message, code)
