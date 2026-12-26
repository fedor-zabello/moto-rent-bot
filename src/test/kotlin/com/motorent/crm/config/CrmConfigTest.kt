package com.motorent.crm.config

import com.motorent.crm.adapter.allrent.AllRentProvider
import com.motorent.crm.adapter.mock.MockRentalProvider
import com.motorent.crm.domain.RentalProvider
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import org.springframework.boot.test.context.runner.ApplicationContextRunner

class CrmConfigTest {

    private val context = ApplicationContextRunner()
        .withUserConfiguration(CrmConfig::class.java)
        .withPropertyValues(
            "crm.provider=allrent",
            "crm.allrent.base-url=http://localhost:1",
            "crm.allrent.api-token=test-token",
        )

    @Test
    fun `allrent provider is selected when configured`() {
        context.run {
            assertThat(it).hasSingleBean(RentalProvider::class.java)
            assertThat(it.getBean(RentalProvider::class.java)).isInstanceOf(AllRentProvider::class.java)
        }
    }

    @Test
    fun `mock provider is selected when configured`() {
        ApplicationContextRunner()
            .withUserConfiguration(CrmConfig::class.java)
            .withPropertyValues("crm.provider=mock", "crm.allrent.base-url=")
            .run {
                assertThat(it).hasSingleBean(RentalProvider::class.java)
                assertThat(it.getBean(RentalProvider::class.java)).isInstanceOf(MockRentalProvider::class.java)
            }
    }

    @Test
    fun `no provider is registered for unknown provider`() {
        ApplicationContextRunner()
            .withUserConfiguration(CrmConfig::class.java)
            .withPropertyValues(
                "crm.provider=unknown",
                "crm.allrent.base-url=http://localhost:1",
                "crm.allrent.api-token=test-token",
            )
            .run {
                assertThat(it).doesNotHaveBean(RentalProvider::class.java)
            }
    }

    @Test
    fun `no provider is registered when base url is blank`() {
        ApplicationContextRunner()
            .withUserConfiguration(CrmConfig::class.java)
            .withPropertyValues("crm.provider=allrent", "crm.allrent.base-url=")
            .run {
                assertThat(it).doesNotHaveBean(RentalProvider::class.java)
            }
    }
}
