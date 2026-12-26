package com.motorent.rental.service

import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.test.context.DynamicPropertyRegistry
import org.springframework.test.context.DynamicPropertySource
import org.springframework.transaction.annotation.Transactional
import org.testcontainers.junit.jupiter.Container
import org.testcontainers.junit.jupiter.Testcontainers
import org.testcontainers.postgresql.PostgreSQLContainer
import java.time.LocalDate

@SpringBootTest
@Testcontainers
@Transactional
class BookingOperationServiceTest {

    @Autowired
    lateinit var service: BookingOperationService

    @Autowired
    lateinit var repository: BookingOperationRepository

    companion object {
        @Container
        @JvmStatic
        val postgres = PostgreSQLContainer("postgres:16-alpine")

        @DynamicPropertySource
        @JvmStatic
        fun configure(registry: DynamicPropertyRegistry) {
            registry.add("spring.datasource.url") { postgres.jdbcUrl }
            registry.add("spring.datasource.username") { postgres.username }
            registry.add("spring.datasource.password") { postgres.password }
        }
    }

    @Test
    fun `two begins with the same key create exactly one operation`() {
        val key = service.idempotencyKey(1L, "m1", LocalDate.of(2027, 1, 10), LocalDate.of(2027, 1, 13))

        val first = service.begin(key, 1L)
        val second = service.begin(key, 1L)

        assertThat(first).isInstanceOf(BeginResult.Proceed::class.java)
        assertThat(second).isInstanceOf(BeginResult.InProgress::class.java)
        assertThat(repository.count()).isEqualTo(1)
    }

    @Test
    fun `begin after done returns already done with the provider id`() {
        val key = service.idempotencyKey(2L, "m1", LocalDate.of(2027, 1, 10), LocalDate.of(2027, 1, 13))

        service.begin(key, 2L)
        service.markDone(key, "b1")

        val result = service.begin(key, 2L)

        assertThat(result).isInstanceOf(BeginResult.AlreadyDone::class.java)
        assertThat((result as BeginResult.AlreadyDone).providerBookingId).isEqualTo("b1")
    }

    @Test
    fun `failed operation is retried`() {
        val key = service.idempotencyKey(3L, "m1", LocalDate.of(2027, 1, 10), LocalDate.of(2027, 1, 13))

        service.begin(key, 3L)
        service.markFailed(key)

        val result = service.begin(key, 3L)

        assertThat(result).isInstanceOf(BeginResult.Proceed::class.java)
    }
}
