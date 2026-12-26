package com.motorent.crm.adapter.allrent

import com.github.tomakehurst.wiremock.WireMockServer
import com.github.tomakehurst.wiremock.client.WireMock.aResponse
import com.github.tomakehurst.wiremock.client.WireMock.equalTo
import com.github.tomakehurst.wiremock.client.WireMock.get
import com.github.tomakehurst.wiremock.client.WireMock.urlPathEqualTo
import com.github.tomakehurst.wiremock.core.WireMockConfiguration
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.springframework.http.HttpHeaders
import org.springframework.web.reactive.function.client.WebClient

class AllRentClientTest {

    private lateinit var wireMock: WireMockServer
    private lateinit var client: AllRentClient

    @BeforeEach
    fun setUp() {
        wireMock = WireMockServer(WireMockConfiguration.options().dynamicPort())
        wireMock.start()
        val webClient = WebClient.builder()
            .baseUrl(wireMock.baseUrl())
            .defaultHeader(HttpHeaders.AUTHORIZATION, "Bearer test-token")
            .build()
        client = AllRentClient(webClient)
    }

    @AfterEach
    fun tearDown() {
        wireMock.stop()
    }

    @Test
    fun `get inventory returns items`() {
        wireMock.stubFor(
            get(urlPathEqualTo("/inventory"))
                .withQueryParam("status", equalTo("available"))
                .willReturn(
                    aResponse()
                        .withStatus(200)
                        .withHeader("Content-Type", "application/json")
                        .withBody(
                            """
                            {"items":[{"id":"42","name":"Yamaha R1","price_per_day":"8000.00","currency":"RUB","status":"available"}]}
                            """.trimIndent()
                        )
                )
        )

        val items = client.getInventory("available")

        assertThat(items).hasSize(1)
        assertThat(items[0].id).isEqualTo("42")
        assertThat(items[0].pricePerDay).isEqualTo("8000.00")
    }

    @Test
    fun `get inventory item returns null on 404`() {
        wireMock.stubFor(
            get(urlPathEqualTo("/inventory/404"))
                .willReturn(
                    aResponse()
                        .withStatus(404)
                        .withHeader("Content-Type", "application/json")
                        .withBody("""{"code":"NOT_FOUND","message":"missing"}""")
                )
        )

        assertThat(client.getInventoryItem("404")).isNull()
    }
}
