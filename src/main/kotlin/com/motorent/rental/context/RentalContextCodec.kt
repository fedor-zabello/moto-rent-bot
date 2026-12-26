package com.motorent.rental.context

import org.springframework.stereotype.Component
import tools.jackson.databind.json.JsonMapper
import tools.jackson.module.kotlin.KotlinModule

/**
 * Serializes [RentalContext] to/from the JSON string stored in the dialog state
 * context. Dates are written as `yyyy-MM-dd` (ISO-8601).
 */
@Component
class RentalContextCodec {

    private val mapper = JsonMapper.builder()
        .addModule(KotlinModule.Builder().build())
        .build()

    fun serialize(context: RentalContext): String = mapper.writeValueAsString(context)

    fun deserialize(json: String?): RentalContext =
        if (json.isNullOrBlank()) RentalContext() else mapper.readValue(json, RentalContext::class.java)
}
