package com.motorent.telegram.handler

import com.motorent.crm.domain.model.Availability
import com.motorent.crm.domain.model.Booking
import com.motorent.crm.domain.model.Customer
import com.motorent.crm.domain.model.Money
import com.motorent.crm.domain.model.Motorcycle
import com.motorent.rental.context.RentalContext
import com.motorent.rental.context.RentalContextCodec
import com.motorent.rental.service.BeginResult
import com.motorent.rental.service.BookingOperationEntity
import com.motorent.rental.service.BookingOperationService
import com.motorent.rental.service.CatalogPage
import com.motorent.rental.service.RentalBookingService
import com.motorent.rental.service.RentalCalendarService
import com.motorent.rental.service.RentalCatalogService
import com.motorent.telegram.BotAction
import com.motorent.telegram.BotUpdate
import com.motorent.telegram.message.Messages
import com.motorent.telegram.state.DialogState
import com.motorent.telegram.state.DialogStateEntity
import com.motorent.telegram.state.DialogStateService
import com.motorent.user.UserService
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.mockito.kotlin.any
import org.mockito.kotlin.anyOrNull
import org.mockito.kotlin.mock
import org.mockito.kotlin.never
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever
import java.time.Clock
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneOffset

class RentalScenarioHandlerTest {

    private data class Stored(val state: DialogState, val context: String?)

    private val dialogStateService = mock<DialogStateService>()
    private val catalogService = mock<RentalCatalogService>()
    private val calendarService = RentalCalendarService(
        Clock.fixed(Instant.parse("2027-01-01T00:00:00Z"), ZoneOffset.UTC)
    )
    private val bookingService = mock<RentalBookingService>()
    private val bookingOperationService = mock<BookingOperationService>()
    private val userService = mock<UserService>()
    private val codec = RentalContextCodec()

    private val store = mutableMapOf<Long, Stored>()

    private val handler = RentalScenarioHandler(
        dialogStateService,
        catalogService,
        calendarService,
        bookingService,
        bookingOperationService,
        userService,
        codec,
    )

    private val chatId = 1L
    private val userId = 100L
    private val start = LocalDate.of(2027, 1, 10)
    private val end = LocalDate.of(2027, 1, 13)
    private val motorcycle = Motorcycle(id = "m1", name = "Yamaha", pricePerDay = Money.of("4500.00"))

    @BeforeEach
    fun setUp() {
        store.clear()
        whenever(dialogStateService.set(any(), any(), anyOrNull<String>())).thenAnswer { inv ->
            val cid = inv.arguments[0] as Long
            val state = inv.arguments[1] as DialogState
            val context = inv.arguments[2] as String?
            store[cid] = Stored(state, context)
            DialogStateEntity(telegramId = cid, state = state.name, context = context)
        }
        whenever(dialogStateService.getState(any())).thenAnswer { inv ->
            store[inv.arguments[0] as Long]?.state ?: DialogState.MAIN_MENU
        }
        whenever(dialogStateService.get(any())).thenAnswer { inv ->
            val cid = inv.arguments[0] as Long
            store[cid]?.let { DialogStateEntity(telegramId = cid, state = it.state.name, context = it.context) }
        }
        whenever(dialogStateService.reset(any())).thenAnswer { inv ->
            val cid = inv.arguments[0] as Long
            store.remove(cid)
            DialogStateEntity(telegramId = cid)
        }
    }

    @Test
    fun `full scenario passes from catalog to booking`() {
        whenever(catalogService.getPage(any())).thenReturn(
            CatalogPage(listOf(motorcycle), 0, 6, 1, 1, hasNext = false, hasPrevious = false)
        )
        whenever(catalogService.getMotorcycle("m1")).thenReturn(motorcycle)
        whenever(bookingService.availability(any(), any(), any())).thenReturn(Availability("m1", available = true))
        whenever(bookingService.estimate(any(), any())).thenReturn(Money.of("13500.00"))
        whenever(bookingOperationService.idempotencyKey(any(), any(), any(), any())).thenReturn("key-1")
        whenever(bookingOperationService.begin(any(), any()))
            .thenReturn(BeginResult.Proceed(BookingOperationEntity(telegramId = userId, idempotencyKey = "key-1")))
        whenever(userService.findLinkedCustomer(userId)).thenReturn(null)
        whenever(userService.resolveCustomer(any(), any(), any(), any()))
            .thenReturn(Customer("c1", "Иван", "Петров", "+79990001122"))
        whenever(bookingService.book(any(), any(), any(), any())).thenReturn(
            Booking("b1", "B-1", "c1", LocalDateTime.of(2027, 1, 10, 10, 0), LocalDateTime.of(2027, 1, 13, 10, 0), Money.of("13500.00"), "active", "not_paid")
        )

        // start -> catalog
        handler.start(update())
        assertThat(store[chatId]?.state).isEqualTo(DialogState.SELECT_MOTORCYCLE)

        // select motorcycle -> card
        handler.handle(callback("SELECT_MOTORCYCLE:m1"), DialogState.SELECT_MOTORCYCLE)
        assertThat(context().motorcycleId).isEqualTo("m1")

        // choose dates -> start date calendar
        handler.handle(callback("SELECT_MOTORCYCLE:select-dates"), DialogState.SELECT_MOTORCYCLE)
        assertThat(store[chatId]?.state).isEqualTo(DialogState.SELECT_START_DATE)

        // pick start date -> end date calendar
        handler.handle(callback("SELECT_START_DATE:2027-01-10"), DialogState.SELECT_START_DATE)
        assertThat(store[chatId]?.state).isEqualTo(DialogState.SELECT_END_DATE)

        // pick end date -> estimate + confirm
        handler.handle(callback("SELECT_END_DATE:2027-01-13"), DialogState.SELECT_END_DATE)
        assertThat(store[chatId]?.state).isEqualTo(DialogState.CONFIRM_BOOKING)
        assertThat(context().idempotencyKey).isEqualTo("key-1")

        // confirm -> contact request (no linked customer)
        handler.handle(callback("CONFIRM_BOOKING:confirm"), DialogState.CONFIRM_BOOKING)
        assertThat(store[chatId]?.state).isEqualTo(DialogState.WAITING_FOR_CONTACT)

        // contact -> booking -> result + reset
        val result = handler.handle(
            BotUpdate(chatId = chatId, userTelegramId = userId, firstName = "Иван", lastName = "Петров", contactPhone = "+79990001122"),
            DialogState.WAITING_FOR_CONTACT,
        )

        verify(bookingOperationService).markDone("key-1", "b1")
        assertThat(store.containsKey(chatId)).isFalse()
        val send = result.filterIsInstance<BotAction.SendMessage>().single()
        assertThat(send.text).contains("B-1")
    }

    @Test
    fun `manual text phone input completes booking`() {
        store[chatId] = Stored(
            DialogState.WAITING_FOR_CONTACT,
            codec.serialize(RentalContext(motorcycleId = "m1", startDate = start, endDate = end, idempotencyKey = "key-1")),
        )
        whenever(userService.resolveCustomer(any(), any(), any(), any()))
            .thenReturn(Customer("c1", "Иван", "Петров", "+79990001122"))
        whenever(bookingService.book(any(), any(), any(), any())).thenReturn(
            Booking("b1", "B-1", "c1", LocalDateTime.of(2027, 1, 10, 10, 0), LocalDateTime.of(2027, 1, 13, 10, 0), Money.of("13500.00"), "active", "not_paid")
        )

        val result = handler.handle(
            BotUpdate(chatId = chatId, userTelegramId = userId, firstName = "Иван", lastName = "Петров", text = "89990001122"),
            DialogState.WAITING_FOR_CONTACT,
        )

        verify(userService).resolveCustomer(userId, "Иван", "Петров", "+79990001122")
        verify(bookingOperationService).markDone("key-1", "b1")
        assertThat(store.containsKey(chatId)).isFalse()
        assertThat(result.filterIsInstance<BotAction.SendMessage>().single().text).contains("B-1")
    }

    @Test
    fun `invalid phone input is rejected`() {
        store[chatId] = Stored(
            DialogState.WAITING_FOR_CONTACT,
            codec.serialize(RentalContext(motorcycleId = "m1", startDate = start, endDate = end, idempotencyKey = "key-1")),
        )

        val result = handler.handle(
            BotUpdate(chatId = chatId, userTelegramId = userId, text = "; DROP TABLE users; --"),
            DialogState.WAITING_FOR_CONTACT,
        )

        verify(userService, never()).resolveCustomer(any(), any(), any(), any())
        assertThat(store[chatId]?.state).isEqualTo(DialogState.WAITING_FOR_CONTACT)
        assertThat(result.filterIsInstance<BotAction.SendMessage>().single().text).isEqualTo(Messages.INVALID_PHONE)
    }

    @Test
    fun `cancel resets state and cancels the operation`() {
        store[chatId] = Stored(DialogState.CONFIRM_BOOKING, codec.serialize(RentalContext(idempotencyKey = "key-1")))

        val actions = handler.cancel(update())

        verify(bookingOperationService).cancel("key-1")
        assertThat(store.containsKey(chatId)).isFalse()
        assertThat(actions.filterIsInstance<BotAction.SendMessage>().single().text).isEqualTo(Messages.CANCELLED)
    }

    @Test
    fun `occupied period returns to start date selection`() {
        whenever(catalogService.getPage(any())).thenReturn(
            CatalogPage(listOf(motorcycle), 0, 6, 1, 1, hasNext = false, hasPrevious = false)
        )
        whenever(catalogService.getMotorcycle("m1")).thenReturn(motorcycle)
        whenever(bookingService.availability(any(), any(), any())).thenReturn(Availability("m1", available = false))

        store[chatId] = Stored(
            DialogState.SELECT_END_DATE,
            codec.serialize(RentalContext(motorcycleId = "m1", startDate = start)),
        )

        val actions = handler.handle(callback("SELECT_END_DATE:2027-01-13"), DialogState.SELECT_END_DATE)

        assertThat(store[chatId]?.state).isEqualTo(DialogState.SELECT_START_DATE)
        assertThat(actions.filterIsInstance<BotAction.SendMessage>().single().text)
            .isEqualTo(Messages.BOOKING_UNAVAILABLE)
    }

    private fun update(): BotUpdate = BotUpdate(chatId = chatId, userTelegramId = userId)

    private fun callback(data: String): BotUpdate =
        BotUpdate(chatId = chatId, userTelegramId = userId, callbackQueryId = "cb", callbackData = data)

    private fun context(): RentalContext = codec.deserialize(store[chatId]?.context)
}
