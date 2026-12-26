package com.motorent.crm.adapter.allrent

import com.github.tomakehurst.wiremock.WireMockServer
import com.github.tomakehurst.wiremock.client.WireMock.aResponse
import com.github.tomakehurst.wiremock.client.WireMock.get
import com.github.tomakehurst.wiremock.client.WireMock.urlPathEqualTo
import com.github.tomakehurst.wiremock.core.WireMockConfiguration
import com.motorent.common.exception.BookingConflictException
import com.motorent.common.exception.CrmAuthException
import com.motorent.common.exception.CrmConflictException
import com.motorent.common.exception.ExternalServiceException
import com.motorent.common.exception.NotFoundException
import com.motorent.common.exception.RateLimitException
import com.motorent.common.exception.ValidationException
import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.api.Assertions.assertThatThrownBy
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.springframework.http.HttpHeaders
import org.springframework.web.reactive.function.client.WebClient

class AllRentErrorMappingTest {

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
    fun `TOKEN_MISSING maps to auth exception`() {
        stubError(400, """{"code":"TOKEN_MISSING","message":"token"}""")
        assertThatThrownBy { client.getInventory() }.isInstanceOf(CrmAuthException::class.java)
    }

    @Test
    fun `ACCESS_DENIED maps to auth exception`() {
        stubError(403, """{"code":"ACCESS_DENIED","message":"denied"}""")
        assertThatThrownBy { client.getInventory() }.isInstanceOf(CrmAuthException::class.java)
    }

    @Test
    fun `NOT_FOUND maps to not found exception`() {
        stubError(404, """{"code":"NOT_FOUND","message":"missing"}""")
        assertThatThrownBy { client.getInventory() }.isInstanceOf(NotFoundException::class.java)
    }

    @Test
    fun `INVENTORY_BUSY maps to booking conflict`() {
        stubError(409, """{"code":"INVENTORY_BUSY","message":"busy"}""")
        assertThatThrownBy { client.getInventory() }.isInstanceOf(BookingConflictException::class.java)
    }

    @Test
    fun `CONFLICT maps to conflict exception`() {
        stubError(409, """{"code":"CONFLICT","message":"conflict"}""")
        assertThatThrownBy { client.getInventory() }.isInstanceOf(CrmConflictException::class.java)
    }

    @Test
    fun `VALIDATION_FAILED maps to validation exception`() {
        stubError(422, """{"code":"VALIDATION_FAILED","message":"invalid"}""")
        assertThatThrownBy { client.getInventory() }.isInstanceOf(ValidationException::class.java)
    }

    @Test
    fun `429 RATE_LIMITED maps to rate limit with retry after`() {
        wireMock.stubFor(
            get(urlPathEqualTo("/inventory"))
                .willReturn(
                    aResponse()
                        .withStatus(429)
                        .withHeader("Retry-After", "60")
                        .withHeader("Content-Type", "application/json")
                        .withBody("""{"code":"RATE_LIMITED","message":"slow down"}""")
                )
        )

        assertThatThrownBy { client.getInventory() }
            .isInstanceOfSatisfying(RateLimitException::class.java) {
                assertThat(it.retryAfterSeconds).isEqualTo(60)
            }
    }

    @Test
    fun `5xx maps to external service exception`() {
        stubError(500, """{"code":"INTERNAL","message":"boom"}""")
        assertThatThrownBy { client.getInventory() }.isInstanceOf(ExternalServiceException::class.java)
    }

    private fun stubError(status: Int, body: String) {
        wireMock.stubFor(
            get(urlPathEqualTo("/inventory"))
                .willReturn(
                    aResponse().withStatus(status).withHeader("Content-Type", "application/json").withBody(body)
                )
        )
    }
}
