package com.motorent.crm.adapter.allrent.dto

import com.fasterxml.jackson.annotation.JsonIgnoreProperties
import com.fasterxml.jackson.annotation.JsonProperty

@JsonIgnoreProperties(ignoreUnknown = true)
data class InventoryItemDto(
    val id: String,
    val name: String,
    val description: String? = null,
    @JsonProperty("price_per_day") val pricePerDay: String? = null,
    val currency: String? = null,
    val status: String? = null,
    val specs: Map<String, Any?>? = emptyMap(),
)

@JsonIgnoreProperties(ignoreUnknown = true)
data class InventoryListDto(
    val items: List<InventoryItemDto> = emptyList(),
)
