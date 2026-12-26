package com.motorent.user

import com.motorent.crm.domain.RentalProvider
import com.motorent.crm.domain.model.Customer
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import org.mockito.kotlin.any
import org.mockito.kotlin.mock
import org.mockito.kotlin.never
import org.mockito.kotlin.times
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever

class UserServiceTest {

    private val provider = mock<RentalProvider>()
    private val repository = mock<UserRepository>()
    private val service = UserService(repository, provider)

    @Test
    fun `creates link once and does not duplicate the customer`() {
        val customer = Customer(id = "c1", firstName = "Иван", lastName = "Петров", phone = "+79990001122")
        whenever(repository.findByTelegramId(1L)).thenReturn(null)
        whenever(provider.findCustomerByPhone("+79990001122")).thenReturn(null)
        whenever(provider.createCustomer(any())).thenReturn(customer)
        whenever(repository.save(any())).thenAnswer { it.arguments[0] as UserEntity }

        val first = service.resolveCustomer(1L, "Иван", "Петров", "+79990001122")

        assertThat(first.id).isEqualTo("c1")
        verify(provider).createCustomer(any())

        val linked = UserEntity(telegramId = 1L).apply {
            crmCustomerId = "c1"
            phone = "+79990001122"
        }
        whenever(repository.findByTelegramId(1L)).thenReturn(linked)

        val second = service.resolveCustomer(1L, "Иван", "Петров", "+79990001122")

        assertThat(second.id).isEqualTo("c1")
        verify(provider, times(1)).createCustomer(any())
    }

    @Test
    fun `reuses existing customer found by phone`() {
        val customer = Customer(id = "c9", firstName = "Анна", lastName = "Иванова", phone = "+79990002233")
        whenever(repository.findByTelegramId(2L)).thenReturn(null)
        whenever(provider.findCustomerByPhone("+79990002233")).thenReturn(customer)
        whenever(repository.save(any())).thenAnswer { it.arguments[0] as UserEntity }

        val result = service.resolveCustomer(2L, "Анна", "Иванова", "+79990002233")

        assertThat(result.id).isEqualTo("c9")
        verify(provider, never()).createCustomer(any())
        verify(repository).save(any())
    }
}
