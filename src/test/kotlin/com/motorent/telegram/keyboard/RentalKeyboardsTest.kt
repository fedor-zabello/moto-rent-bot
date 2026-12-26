package com.motorent.telegram.keyboard

import com.motorent.crm.domain.model.Money
import com.motorent.crm.domain.model.Motorcycle
import com.motorent.rental.service.CatalogPage
import com.motorent.telegram.state.DialogState
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import java.time.LocalDate
import java.time.YearMonth

class RentalCatalogKeyboardTest {

    @Test
    fun `catalog buttons use select motorcycle prefix`() {
        val page = CatalogPage(
            items = listOf(Motorcycle(id = "m1", name = "Bike", pricePerDay = Money.of("1000.00"))),
            page = 0,
            size = 6,
            totalItems = 1,
            totalPages = 1,
            hasNext = false,
            hasPrevious = false,
        )

        val markup = RentalCatalogKeyboard.buildCatalog(page)

        val callbackData = markup.keyboard.flatten().mapNotNull { it.callbackData }
        assertThat(callbackData).isNotEmpty()
        assertThat(callbackData).allMatch { it.startsWith("SELECT_MOTORCYCLE:") }
    }

    @Test
    fun `card buttons use select motorcycle prefix`() {
        val markup = RentalCatalogKeyboard.buildCard()

        val callbackData = markup.keyboard.flatten().mapNotNull { it.callbackData }
        assertThat(callbackData).isNotEmpty()
        assertThat(callbackData).allMatch { it.startsWith("SELECT_MOTORCYCLE:") }
    }
}

class RentalCalendarKeyboardTest {

    @Test
    fun `calendar buttons use state prefix`() {
        val markup = RentalCalendarKeyboard.build(
            DialogState.SELECT_START_DATE,
            YearMonth.of(2027, 1),
            0,
            LocalDate.of(2027, 1, 15),
        )

        val callbackData = markup.keyboard.flatten().mapNotNull { it.callbackData }
        assertThat(callbackData).isNotEmpty()
        assertThat(callbackData).allMatch { it.startsWith("SELECT_START_DATE:") }
    }

    @Test
    fun `end date calendar uses end date prefix`() {
        val markup = RentalCalendarKeyboard.build(
            DialogState.SELECT_END_DATE,
            YearMonth.of(2027, 1),
            0,
            LocalDate.of(2027, 1, 15),
        )

        val callbackData = markup.keyboard.flatten().mapNotNull { it.callbackData }
        assertThat(callbackData).allMatch { it.startsWith("SELECT_END_DATE:") }
    }
}

class RentalConfirmKeyboardTest {

    @Test
    fun `confirm buttons use confirm booking prefix`() {
        val markup = RentalConfirmKeyboard.build()

        val callbackData = markup.keyboard.flatten().mapNotNull { it.callbackData }
        assertThat(callbackData).isNotEmpty()
        assertThat(callbackData).allMatch { it.startsWith("CONFIRM_BOOKING:") }
    }
}
