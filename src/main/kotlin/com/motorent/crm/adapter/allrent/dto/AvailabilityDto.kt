package com.motorent.crm.adapter.allrent.dto

import com.fasterxml.jackson.annotation.JsonIgnoreProperties
import com.fasterxml.jackson.annotation.JsonProperty

@JsonIgnoreProperties(ignoreUnknown = true)
data class AvailabilityDto(
    val available: Boolean,
    @JsonProperty("item_id") val itemId: String? = null,
    val start: String? = null,
    val end: String? = null,
)
