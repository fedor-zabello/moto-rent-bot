package com.motorent.crm.adapter.allrent

import com.github.tomakehurst.wiremock.WireMockServer
import com.github.tomakehurst.wiremock.client.WireMock.aResponse
import com.github.tomakehurst.wiremock.client.WireMock.equalTo
import com.github.tomakehurst.wiremock.client.WireMock.get
import com.github.tomakehurst.wiremock.client.WireMock.post
import com.github.tomakehurst.wiremock.client.WireMock.urlPathEqualTo
import com.github.tomakehurst.wiremock.core.WireMockConfiguration
import com.motorent.crm.domain.model.NewBooking
import com.motorent.crm.domain.model.NewCustomer
import com.motorent.rental.config.RentalProperties
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.springframework.http.HttpHeaders
import org.springframework.web.reactive.function.client.WebClient
import java.time.LocalDate
import java.time.LocalDateTime

class AllRentProviderTest {

    private lateinit var wireMock: WireMockServer
    private lateinit var provider: AllRentProvider

    @BeforeEach
    fun setUp() {
        wireMock = WireMockServer(WireMockConfiguration.options().dynamicPort())
        wireMock.start()
        val webClient = WebClient.builder()
            .baseUrl(wireMock.baseUrl())
            .defaultHeader(HttpHeaders.AUTHORIZATION, "Bearer test-token")
            .build()
        provider = AllRentProvider(AllRentClient(webClient), RentalProperties())
    }

    @AfterEach
    fun tearDown() {
        wireMock.stop()
    }

    @Test
    fun `get motorcycles returns catalog from inventory`() {
        wireMock.stubFor(
            get(urlPathEqualTo("/inventory"))
                .withQueryParam("status", equalTo("available"))
                .willReturn(json(200, """{"items":[{"id":"42","name":"Yamaha R1","price_per_day":"8000.00","currency":"RUB","status":"available"}]}"""))
        )

        val motorcycles = provider.getMotorcycles()

        assertThat(motorcycles).hasSize(1)
        assertThat(motorcycles[0].id).isEqualTo("42")
        assertThat(motorcycles[0].pricePerDay.toPlainString()).isEqualTo("8000.00")
    }

    @Test
    fun `get motorcycle by id`() {
        wireMock.stubFor(
            get(urlPathEqualTo("/inventory/42"))
                .willReturn(json(200, """{"id":"42","name":"Yamaha R1","price_per_day":"8000.00","currency":"RUB"}"""))
        )

        val motorcycle = provider.getMotorcycle("42")

        assertThat(motorcycle).isNotNull
        assertThat(motorcycle!!.name).isEqualTo("Yamaha R1")
    }

    @Test
    fun `get availability converts dates to datetimes`() {
        wireMock.stubFor(
            get(urlPathEqualTo("/availability"))
                .withQueryParam("item_id", equalTo("42"))
                .withQueryParam("start", equalTo("2027-01-10T10:00"))
                .withQueryParam("end", equalTo("2027-01-13T10:00"))
                .willReturn(json(200, """{"available":true,"item_id":"42"}"""))
        )

        val availability = provider.getAvailability("42", LocalDate.of(2027, 1, 10), LocalDate.of(2027, 1, 13))

        assertThat(availability.available).isTrue()
        assertThat(availability.motorcycleId).isEqualTo("42")
    }

    @Test
    fun `find customer by phone`() {
        wireMock.stubFor(
            get(urlPathEqualTo("/customers"))
                .withQueryParam("phone", equalTo("79991234567"))
                .willReturn(json(200, """{"items":[{"id":"7","first_name":"Иван","last_name":"Иванов","phone":"79991234567"}]}"""))
        )

        val customer = provider.findCustomerByPhone("79991234567")

        assertThat(customer).isNotNull
        assertThat(customer!!.id).isEqualTo("7")
    }

    @Test
    fun `create customer`() {
        wireMock.stubFor(
            post(urlPathEqualTo("/customers"))
                .willReturn(json(200, """{"id":"8","first_name":"Иван","last_name":"Иванов","phone":"79991234567"}"""))
        )

        val customer = provider.createCustomer(NewCustomer(firstName = "Иван", lastName = "Иванов", phone = "79991234567"))

        assertThat(customer.id).isEqualTo("8")
    }

    @Test
    fun `create booking`() {
        wireMock.stubFor(
            post(urlPathEqualTo("/rents"))
                .willReturn(json(200, """{"id":"100","number":"A-81","customer_id":"7","total_price":"24000.00","currency":"RUB","status":"active","payment_status":"pending"}"""))
        )

        val booking = provider.createBooking(
            NewBooking(
                customerId = "7",
                start = LocalDateTime.of(2027, 1, 10, 10, 0),
                end = LocalDateTime.of(2027, 1, 13, 10, 0),
                itemIds = listOf("42"),
            )
        )

        assertThat(booking.id).isEqualTo("100")
        assertThat(booking.number).isEqualTo("A-81")
        assertThat(booking.totalPrice.toPlainString()).isEqualTo("24000.00")
    }

    private fun json(status: Int, body: String) =
        aResponse().withStatus(status).withHeader("Content-Type", "application/json").withBody(body)
}
