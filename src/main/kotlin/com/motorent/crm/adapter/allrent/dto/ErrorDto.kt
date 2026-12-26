package com.motorent.crm.adapter.allrent.dto

import com.fasterxml.jackson.annotation.JsonIgnoreProperties

/**
 * Assumed shape of an AllRent error body:
 * `{ "code": "INVENTORY_BUSY", "message": "..." }`.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
data class ErrorDto(
    val code: String? = null,
    val message: String? = null,
)
