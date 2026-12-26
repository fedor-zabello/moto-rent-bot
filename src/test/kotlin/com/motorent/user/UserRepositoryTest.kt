package com.motorent.user

import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.api.Assertions.assertThatThrownBy
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.dao.DataIntegrityViolationException
import org.springframework.test.context.DynamicPropertyRegistry
import org.springframework.test.context.DynamicPropertySource
import org.testcontainers.junit.jupiter.Container
import org.testcontainers.junit.jupiter.Testcontainers
import org.testcontainers.postgresql.PostgreSQLContainer

@SpringBootTest
@Testcontainers
class UserRepositoryTest {

    @Autowired
    lateinit var repository: UserRepository

    @BeforeEach
    fun cleanUp() {
        repository.deleteAll()
    }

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
    fun `saves and finds by telegram id`() {
        repository.saveAndFlush(
            UserEntity(telegramId = 1L, crmCustomerId = "c1", phone = "+79990001122")
        )

        val loaded = repository.findByTelegramId(1L)

        assertThat(loaded).isNotNull
        assertThat(loaded!!.crmCustomerId).isEqualTo("c1")
        assertThat(loaded.phone).isEqualTo("+79990001122")
    }

    @Test
    fun `duplicate telegram id violates unique constraint`() {
        repository.saveAndFlush(UserEntity(telegramId = 2L))

        assertThatThrownBy {
            repository.saveAndFlush(UserEntity(telegramId = 2L))
        }.isInstanceOf(DataIntegrityViolationException::class.java)
    }
}
