package com.motorent.rental.service

import com.motorent.crm.domain.RentalProvider
import com.motorent.crm.domain.model.Money
import com.motorent.crm.domain.model.Motorcycle
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import org.mockito.kotlin.mock
import org.mockito.kotlin.whenever

class RentalCatalogServiceTest {

    @Test
    fun `returns motorcycles from the provider port`() {
        val provider = mock<RentalProvider>()
        val motorcycles = listOf(
            Motorcycle(id = "42", name = "Yamaha R1", pricePerDay = Money.of("8000.00")),
        )
        whenever(provider.getMotorcycles()).thenReturn(motorcycles)

        val service = RentalCatalogService(provider)

        assertThat(service.getAvailableMotorcycles()).containsExactlyElementsOf(motorcycles)
    }
}
