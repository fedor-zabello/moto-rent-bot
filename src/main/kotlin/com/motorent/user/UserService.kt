package com.motorent.user

import com.motorent.crm.domain.RentalProvider
import com.motorent.crm.domain.model.Customer
import com.motorent.crm.domain.model.NewCustomer
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.Instant

/**
 * Resolves the CRM customer linked to a Telegram user, creating the customer in
 * the CRM when it does not exist yet. The link lives in our own `users` table,
 * so a customer is never created twice for the same Telegram user.
 */
@Service
class UserService(
    private val userRepository: UserRepository,
    private val rentalProvider: RentalProvider,
) {

    /**
     * Returns the already-linked CRM customer, or `null` when the Telegram user
     * has no stored link yet.
     */
    @Transactional(readOnly = true)
    fun findLinkedCustomer(telegramId: Long): Customer? {
        val entity = userRepository.findByTelegramId(telegramId) ?: return null
        val customerId = entity.crmCustomerId ?: return null
        return Customer(
            id = customerId,
            firstName = "",
            lastName = "",
            phone = entity.phone ?: "",
        )
    }

    /**
     * Resolves (and, when needed, creates) the CRM customer and persists the
     * Telegram-to-CRM link. Reuses the existing link on subsequent calls.
     */
    @Transactional
    fun resolveCustomer(telegramId: Long, firstName: String, lastName: String, phone: String): Customer {
        val existing = userRepository.findByTelegramId(telegramId)
        existing?.crmCustomerId?.let { customerId ->
            return Customer(id = customerId, firstName = firstName, lastName = lastName, phone = existing.phone ?: phone)
        }

        val customer = rentalProvider.findCustomerByPhone(phone)
            ?: rentalProvider.createCustomer(NewCustomer(firstName = firstName, lastName = lastName, phone = phone))

        val entity = existing ?: UserEntity(telegramId = telegramId)
        entity.crmCustomerId = customer.id
        entity.phone = phone
        entity.updatedAt = Instant.now()
        userRepository.save(entity)

        return customer
    }
}
