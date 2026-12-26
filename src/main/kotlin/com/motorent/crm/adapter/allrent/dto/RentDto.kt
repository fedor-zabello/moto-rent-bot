package com.motorent.crm.adapter.allrent.dto

import com.fasterxml.jackson.annotation.JsonIgnoreProperties
import com.fasterxml.jackson.annotation.JsonProperty

@JsonIgnoreProperties(ignoreUnknown = true)
data class RentDto(
    val id: String,
    val number: String? = null,
    @JsonProperty("customer_id") val customerId: String? = null,
    val start: String? = null,
    val end: String? = null,
    @JsonProperty("total_price") val totalPrice: String? = null,
    val currency: String? = null,
    val status: String? = null,
    @JsonProperty("payment_status") val paymentStatus: String? = null,
)
