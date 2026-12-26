package com.motorent.crm.adapter.allrent.dto

import com.fasterxml.jackson.annotation.JsonIgnoreProperties
import com.fasterxml.jackson.annotation.JsonProperty

@JsonIgnoreProperties(ignoreUnknown = true)
data class CustomerDto(
    val id: String,
    @JsonProperty("first_name") val firstName: String? = null,
    @JsonProperty("last_name") val lastName: String? = null,
    val phone: String? = null,
)

@JsonIgnoreProperties(ignoreUnknown = true)
data class CustomerListDto(
    val items: List<CustomerDto> = emptyList(),
)
