package com.motorent.crm.adapter.allrent

import com.motorent.crm.adapter.allrent.dto.AvailabilityDto
import com.motorent.crm.adapter.allrent.dto.CreateCustomerRequest
import com.motorent.crm.adapter.allrent.dto.CreateRentRequest
import com.motorent.crm.adapter.allrent.dto.CustomerDto
import com.motorent.crm.adapter.allrent.dto.CustomerListDto
import com.motorent.crm.adapter.allrent.dto.ErrorDto
import com.motorent.crm.adapter.allrent.dto.InventoryItemDto
import com.motorent.crm.adapter.allrent.dto.InventoryListDto
import com.motorent.crm.adapter.allrent.dto.PingDto
import com.motorent.crm.adapter.allrent.dto.RentDto
import com.motorent.common.exception.CrmException
import com.motorent.common.exception.ExternalServiceException
import org.springframework.http.HttpStatus
import org.springframework.web.reactive.function.client.ClientResponse
import org.springframework.web.reactive.function.client.WebClient
import org.springframework.web.reactive.function.client.WebClientRequestException
import reactor.core.publisher.Mono

/**
 * Low-level HTTP client for the AllRent API v1. Works with DTOs only and
 * translates every error into a [CrmException]. Blocking WebClient calls
 * (`.block()`) are used intentionally — the application is Spring MVC.
 */
class AllRentClient(
    private val webClient: WebClient,
) {

    fun getInventory(status: String = "available"): List<InventoryItemDto> =
        block(
            webClient.get()
                .uri { builder -> builder.path("/inventory").queryParam("status", status).build() }
                .retrieve()
                .onStatus({ it.isError }, ::readCrmException)
                .bodyToMono(InventoryListDto::class.java)
        )?.items ?: emptyList()

    fun getInventoryItem(id: String): InventoryItemDto? =
        block(
            webClient.get()
                .uri("/inventory/{id}", id)
                .exchangeToMono { response ->
                    when {
                        response.statusCode() == HttpStatus.NOT_FOUND ->
                            response.releaseBody().then(Mono.empty<InventoryItemDto>())
                        response.statusCode().isError ->
                            readCrmException(response).flatMap { e -> Mono.error<InventoryItemDto>(e) }
                        else -> response.bodyToMono(InventoryItemDto::class.java)
                    }
                }
        )

    fun getAvailability(itemId: String, start: String, end: String): AvailabilityDto =
        block(
            webClient.get()
                .uri { builder ->
                    builder.path("/availability")
                        .queryParam("item_id", itemId)
                        .queryParam("start", start)
                        .queryParam("end", end)
                        .build()
                }
                .retrieve()
                .onStatus({ it.isError }, ::readCrmException)
                .bodyToMono(AvailabilityDto::class.java)
        ) ?: throw ExternalServiceException("Empty availability response")

    fun findCustomersByPhone(phone: String): List<CustomerDto> =
        block(
            webClient.get()
                .uri { builder -> builder.path("/customers").queryParam("phone", phone).build() }
                .retrieve()
                .onStatus({ it.isError }, ::readCrmException)
                .bodyToMono(CustomerListDto::class.java)
        )?.items ?: emptyList()

    fun createCustomer(request: CreateCustomerRequest): CustomerDto =
        block(
            webClient.post()
                .uri("/customers")
                .bodyValue(request)
                .retrieve()
                .onStatus({ it.isError }, ::readCrmException)
                .bodyToMono(CustomerDto::class.java)
        ) ?: throw ExternalServiceException("Empty customer response")

    fun createRent(request: CreateRentRequest): RentDto =
        block(
            webClient.post()
                .uri("/rents")
                .bodyValue(request)
                .retrieve()
                .onStatus({ it.isError }, ::readCrmException)
                .bodyToMono(RentDto::class.java)
        ) ?: throw ExternalServiceException("Empty rent response")

    fun ping(): PingDto? =
        block(
            webClient.get()
                .uri("/ping")
                .retrieve()
                .onStatus({ it.isError }, ::readCrmException)
                .bodyToMono(PingDto::class.java)
        )

    private fun readCrmException(response: ClientResponse): Mono<CrmException> =
        response.bodyToMono(ErrorDto::class.java)
            .onErrorResume { Mono.empty() }
            .defaultIfEmpty(ErrorDto())
            .map { AllRentErrorMapper.map(response.statusCode().value(), it.code, retryAfterSeconds(response)) }

    private fun retryAfterSeconds(response: ClientResponse): Long? =
        response.headers().header("Retry-After").firstOrNull()?.toLongOrNull()

    private fun <T : Any> block(mono: Mono<T>): T? =
        try {
            mono.onErrorMap(WebClientRequestException::class.java) {
                ExternalServiceException("CRM is temporarily unavailable", it)
            }.block()
        } catch (e: WebClientRequestException) {
            throw ExternalServiceException("CRM is temporarily unavailable", e)
        }
}
