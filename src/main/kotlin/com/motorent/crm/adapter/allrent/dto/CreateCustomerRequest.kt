package com.motorent.crm.adapter.allrent.dto

import com.fasterxml.jackson.annotation.JsonProperty

data class CreateCustomerRequest(
    @JsonProperty("last_name") val lastName: String,
    @JsonProperty("first_name") val firstName: String,
    val phone: String,
)
