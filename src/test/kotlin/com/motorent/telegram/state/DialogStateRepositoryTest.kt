package com.motorent.telegram.state

import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.jdbc.core.JdbcTemplate
import org.springframework.test.context.DynamicPropertyRegistry
import org.springframework.test.context.DynamicPropertySource
import org.testcontainers.containers.PostgreSQLContainer
import org.testcontainers.junit.jupiter.Container
import org.testcontainers.junit.jupiter.Testcontainers
import java.time.Instant

@SpringBootTest
@Testcontainers
class DialogStateRepositoryTest {

    @Autowired
    lateinit var repository: DialogStateRepository

    @Autowired
    lateinit var jdbcTemplate: JdbcTemplate

    companion object {
        @Container
        @JvmStatic
        val postgres: PostgreSQLContainer<*> = PostgreSQLContainer("postgres:16-alpine")

        @DynamicPropertySource
        @JvmStatic
        fun configure(registry: DynamicPropertyRegistry) {
            registry.add("spring.datasource.url") { postgres.jdbcUrl }
            registry.add("spring.datasource.username") { postgres.username }
            registry.add("spring.datasource.password") { postgres.password }
        }
    }

    @Test
    fun `migration creates dialog_states table and flyway history`() {
        val tables = jdbcTemplate.queryForObject(
            "select count(*) from information_schema.tables where table_name = 'dialog_states'",
            Int::class.java,
        ) ?: 0
        assertThat(tables).isEqualTo(1)

        val migrations = jdbcTemplate.queryForObject(
            "select count(*) from flyway_schema_history where success = true",
            Int::class.java,
        ) ?: 0
        assertThat(migrations).isGreaterThanOrEqualTo(1)
    }

    @Test
    fun `saves and reads dialog state by telegram id`() {
        repository.save(
            DialogStateEntity(
                telegramId = 12345L,
                state = DialogState.SELECT_START_DATE.name,
                context = """{"motorcycleId":"42"}""",
                updatedAt = Instant.now(),
            )
        )

        val loaded = repository.findById(12345L).orElse(null)

        assertThat(loaded).isNotNull
        assertThat(loaded!!.state).isEqualTo(DialogState.SELECT_START_DATE.name)
        assertThat(loaded.context).contains("motorcycleId")
    }
}
