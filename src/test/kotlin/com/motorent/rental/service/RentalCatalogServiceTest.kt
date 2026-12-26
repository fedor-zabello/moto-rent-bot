package com.motorent.rental.service

import com.motorent.common.exception.NotFoundException
import com.motorent.crm.domain.RentalProvider
import com.motorent.crm.domain.model.Money
import com.motorent.crm.domain.model.Motorcycle
import com.motorent.rental.config.RentalProperties
import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.api.Assertions.assertThatThrownBy
import org.junit.jupiter.api.Test
import org.mockito.kotlin.mock
import org.mockito.kotlin.whenever

class RentalCatalogServiceTest {

    @Test
    fun `paginates motorcycles from the provider`() {
        val provider = mock<RentalProvider>()
        val motorcycles = (1..10).map { i ->
            Motorcycle(id = "m$i", name = "Bike $i", pricePerDay = Money.of("1000.00"))
        }
        whenever(provider.getMotorcycles()).thenReturn(motorcycles)

        val service = RentalCatalogService(provider, RentalProperties(pageSize = 4))

        val page0 = service.getPage(0)
        assertThat(page0.items).hasSize(4)
        assertThat(page0.totalItems).isEqualTo(10)
        assertThat(page0.totalPages).isEqualTo(3)
        assertThat(page0.hasNext).isTrue()
        assertThat(page0.hasPrevious).isFalse()

        val page2 = service.getPage(2)
        assertThat(page2.items).hasSize(2)
        assertThat(page2.hasNext).isFalse()
        assertThat(page2.hasPrevious).isTrue()
    }

    @Test
    fun `removed motorcycle id throws not found`() {
        val provider = mock<RentalProvider>()
        whenever(provider.getMotorcycle("gone")).thenReturn(null)

        val service = RentalCatalogService(provider, RentalProperties())

        assertThatThrownBy { service.getMotorcycle("gone") }
            .isInstanceOf(NotFoundException::class.java)
            .hasMessageContaining("недоступен")
    }
}
