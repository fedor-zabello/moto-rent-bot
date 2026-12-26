package com.motorent.crm.adapter.allrent

import org.springframework.boot.context.properties.ConfigurationProperties

@ConfigurationProperties(prefix = "crm.allrent")
data class AllRentProperties(
    val baseUrl: String = "",
    val apiToken: String = "",
)
