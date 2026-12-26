package com.motorent.crm.config

import com.motorent.crm.adapter.allrent.AllRentClient
import com.motorent.crm.adapter.allrent.AllRentProperties
import com.motorent.crm.adapter.allrent.AllRentProvider
import com.motorent.crm.adapter.mock.MockRentalProvider
import com.motorent.crm.domain.RentalProvider
import com.motorent.rental.config.RentalProperties
import org.springframework.boot.autoconfigure.condition.ConditionalOnExpression
import org.springframework.boot.context.properties.EnableConfigurationProperties
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.http.HttpHeaders
import org.springframework.web.reactive.function.client.WebClient

/**
 * Selects the [RentalProvider] implementation by configuration. There is no
 * provider branching in business layers — only this factory knows which
 * adapter to build.
 */
@Configuration
@EnableConfigurationProperties(AllRentProperties::class, RentalProperties::class)
class CrmConfig {

    @Bean
    @ConditionalOnExpression("'\${crm.provider}' == 'allrent' && '\${crm.allrent.base-url}' != ''")
    fun rentalProvider(properties: AllRentProperties, rentalProperties: RentalProperties): RentalProvider {
        val webClient = WebClient.builder()
            .baseUrl(properties.baseUrl)
            .defaultHeader(HttpHeaders.AUTHORIZATION, "Bearer ${properties.apiToken}")
            .build()
        return AllRentProvider(AllRentClient(webClient), rentalProperties)
    }

    @Bean
    @ConditionalOnExpression("'\${crm.provider}' == 'mock'")
    fun mockRentalProvider(): RentalProvider = MockRentalProvider()
}
