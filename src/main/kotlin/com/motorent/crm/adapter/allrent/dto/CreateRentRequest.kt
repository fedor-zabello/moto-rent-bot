package com.motorent.crm.adapter.allrent.dto

import com.fasterxml.jackson.annotation.JsonProperty

data class CreateRentRequest(
    @JsonProperty("customer_id") val customerId: String,
    val start: String,
    val end: String,
    val items: List<String>,
)
