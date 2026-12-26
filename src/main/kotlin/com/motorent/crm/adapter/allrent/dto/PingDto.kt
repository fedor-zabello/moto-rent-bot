package com.motorent.crm.adapter.allrent.dto

import com.fasterxml.jackson.annotation.JsonIgnoreProperties

@JsonIgnoreProperties(ignoreUnknown = true)
data class PingDto(
    val tenant: TenantDto? = null,
)

@JsonIgnoreProperties(ignoreUnknown = true)
data class TenantDto(
    val timezone: String? = null,
)
