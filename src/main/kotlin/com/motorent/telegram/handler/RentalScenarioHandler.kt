package com.motorent.telegram.handler

import com.motorent.common.exception.BookingConflictException
import com.motorent.common.exception.NotFoundException
import com.motorent.rental.context.RentalContext
import com.motorent.rental.context.RentalContextCodec
import com.motorent.rental.service.BeginResult
import com.motorent.rental.service.BookingOperationService
import com.motorent.rental.service.RentalBookingService
import com.motorent.rental.service.RentalCalendarService
import com.motorent.rental.service.RentalCatalogService
import com.motorent.telegram.BotAction
import com.motorent.telegram.BotUpdate
import com.motorent.telegram.keyboard.ContactRequestKeyboard
import com.motorent.telegram.keyboard.MainMenuKeyboard
import com.motorent.telegram.keyboard.RentalCalendarKeyboard
import com.motorent.telegram.keyboard.RentalCatalogKeyboard
import com.motorent.telegram.keyboard.RentalConfirmKeyboard
import com.motorent.telegram.message.Messages
import com.motorent.telegram.state.DialogState
import com.motorent.telegram.state.DialogStateService
import com.motorent.user.UserService
import org.springframework.stereotype.Component
import org.telegram.telegrambots.meta.api.objects.replykeyboard.InlineKeyboardMarkup
import java.time.LocalDate

/**
 * Implements the rental scenario on top of the [DialogState] state machine:
 * catalog → card → calendar → dates → estimate → confirm → contact → booking →
 * result.
 */
@Component
class RentalScenarioHandler(
    private val dialogStateService: DialogStateService,
    private val catalogService: RentalCatalogService,
    private val calendarService: RentalCalendarService,
    private val bookingService: RentalBookingService,
    private val bookingOperationService: BookingOperationService,
    private val userService: UserService,
    private val contextCodec: RentalContextCodec,
) {

    /** Entry point for the "Арендовать мотоцикл" button. */
    fun start(update: BotUpdate): List<BotAction> {
        val chatId = update.chatId
        save(chatId, DialogState.SELECT_MOTORCYCLE, RentalContext())
        return listOf(
            BotAction.SendMessage(chatId, Messages.CATALOG, RentalCatalogKeyboard.buildCatalog(catalogService.getPage(0)))
        )
    }

    /** Entry point for the global "Отменить" text while a rental dialog is open. */
    fun cancel(update: BotUpdate): List<BotAction> {
        val chatId = update.chatId
        context(chatId).idempotencyKey?.let { bookingOperationService.cancel(it) }
        dialogStateService.reset(chatId)
        return listOf(BotAction.SendMessage(chatId, Messages.CANCELLED, MainMenuKeyboard.build()))
    }

    fun handle(update: BotUpdate, state: DialogState): List<BotAction> = when (state) {
        DialogState.SELECT_MOTORCYCLE -> handleSelectMotorcycle(update)
        DialogState.SELECT_START_DATE -> handleDate(update, DialogState.SELECT_START_DATE)
        DialogState.SELECT_END_DATE -> handleDate(update, DialogState.SELECT_END_DATE)
        DialogState.CONFIRM_BOOKING -> handleConfirm(update)
        DialogState.WAITING_FOR_CONTACT -> handleContact(update)
        else -> emptyList()
    }

    private fun handleSelectMotorcycle(update: BotUpdate): List<BotAction> {
        val chatId = update.chatId
        val callbackData = update.callbackData ?: return rePromptCatalog(chatId)
        val payload = callbackData.substringAfter(':')

        return when {
            payload == RentalCatalogKeyboard.PAYLOAD_CANCEL -> cancel(update)
            payload.startsWith("${RentalCatalogKeyboard.PAYLOAD_PAGE}:") -> {
                val page = payload.substringAfter(':').toIntOrNull() ?: 0
                listOf(
                    BotAction.SendMessage(chatId, Messages.CATALOG, RentalCatalogKeyboard.buildCatalog(catalogService.getPage(page)))
                )
            }

            payload == RentalCatalogKeyboard.PAYLOAD_SELECT_DATES -> {
                val ctx = context(chatId).copy(startDate = null, endDate = null, idempotencyKey = null)
                save(chatId, DialogState.SELECT_START_DATE, ctx)
                listOf(BotAction.SendMessage(chatId, Messages.SELECT_START_DATE, startDateKeyboard()))
            }

            else -> {
                val motorcycle = try {
                    catalogService.getMotorcycle(payload)
                } catch (e: NotFoundException) {
                    return listOf(
                        BotAction.SendMessage(chatId, Messages.MOTORCYCLE_UNAVAILABLE, RentalCatalogKeyboard.buildCatalog(catalogService.getPage(0)))
                    )
                }
                val ctx = context(chatId).copy(motorcycleId = motorcycle.id)
                save(chatId, DialogState.SELECT_MOTORCYCLE, ctx)
                listOf(
                    BotAction.SendMessage(chatId, Messages.motorcycleCard(motorcycle), RentalCatalogKeyboard.buildCard())
                )
            }
        }
    }

    private fun handleDate(update: BotUpdate, state: DialogState): List<BotAction> {
        val chatId = update.chatId
        val callbackData = update.callbackData ?: return rePromptCalendar(chatId, state)
        val payload = callbackData.substringAfter(':')
        val ctx = context(chatId)

        return when {
            payload == RentalCalendarKeyboard.PAYLOAD_RESET -> {
                val cleared = ctx.copy(startDate = null, endDate = null, idempotencyKey = null)
                save(chatId, DialogState.SELECT_START_DATE, cleared)
                listOf(BotAction.SendMessage(chatId, Messages.SELECT_START_DATE, startDateKeyboard()))
            }

            payload.startsWith("${RentalCalendarKeyboard.PAYLOAD_MONTH}:") -> {
                val offset = payload.substringAfter(':').toLongOrNull() ?: 0L
                listOf(
                    BotAction.SendMessage(
                        chatId,
                        if (state == DialogState.SELECT_START_DATE) Messages.SELECT_START_DATE else Messages.SELECT_END_DATE,
                        if (state == DialogState.SELECT_START_DATE) startDateKeyboard(offset) else endDateKeyboard(ctx, offset),
                    )
                )
            }

            payload == RentalCalendarKeyboard.PAYLOAD_PAST -> {
                listOf(BotAction.SendMessage(chatId, Messages.PAST_DATE))
            }

            payload == RentalCalendarKeyboard.PAYLOAD_NOOP -> emptyList()

            else -> {
                val date = runCatching { LocalDate.parse(payload) }.getOrNull()
                if (date == null) return emptyList()
                if (state == DialogState.SELECT_START_DATE) {
                    val updated = ctx.copy(startDate = date, endDate = null, idempotencyKey = null)
                    save(chatId, DialogState.SELECT_END_DATE, updated)
                    listOf(BotAction.SendMessage(chatId, Messages.SELECT_END_DATE, endDateKeyboard(updated)))
                } else {
                    handleEndDate(update, ctx, date)
                }
            }
        }
    }

    private fun handleEndDate(update: BotUpdate, ctx: RentalContext, date: LocalDate): List<BotAction> {
        val chatId = update.chatId
        val start = ctx.startDate
        if (start == null) {
            val cleared = ctx.copy(endDate = null, idempotencyKey = null)
            save(chatId, DialogState.SELECT_START_DATE, cleared)
            return listOf(BotAction.SendMessage(chatId, Messages.SELECT_START_DATE, startDateKeyboard()))
        }
        if (!date.isAfter(start)) {
            return listOf(BotAction.SendMessage(chatId, Messages.END_BEFORE_START, endDateKeyboard(ctx)))
        }
        return showEstimate(update, ctx.copy(endDate = date))
    }

    private fun showEstimate(update: BotUpdate, ctx: RentalContext): List<BotAction> {
        val chatId = update.chatId
        val telegramId = telegramId(update)
        val motorcycleId = ctx.motorcycleId ?: return resetToStart(chatId, Messages.MOTORCYCLE_UNAVAILABLE)
        val start = ctx.startDate ?: return resetToStart(chatId, Messages.SELECT_START_DATE)
        val end = ctx.endDate ?: return resetToStart(chatId, Messages.SELECT_START_DATE)

        val motorcycle = try {
            catalogService.getMotorcycle(motorcycleId)
        } catch (e: NotFoundException) {
            return resetToStart(chatId, Messages.MOTORCYCLE_UNAVAILABLE)
        }

        if (!bookingService.availability(motorcycleId, start, end).available) {
            return resetToStart(chatId, Messages.BOOKING_UNAVAILABLE)
        }

        val days = calendarService.daysBetween(start, end)
        val total = bookingService.estimate(motorcycle, days)
        val key = bookingOperationService.idempotencyKey(telegramId, motorcycleId, start, end)
        save(chatId, DialogState.CONFIRM_BOOKING, ctx.copy(idempotencyKey = key))

        return listOf(
            BotAction.SendMessage(chatId, Messages.estimateMessage(days, total), RentalConfirmKeyboard.build())
        )
    }

    private fun handleConfirm(update: BotUpdate): List<BotAction> {
        val chatId = update.chatId
        val callbackData = update.callbackData ?: return emptyList()
        val payload = callbackData.substringAfter(':')
        val ctx = context(chatId)

        return when (payload) {
            RentalConfirmKeyboard.PAYLOAD_CANCEL -> cancel(update)

            RentalConfirmKeyboard.PAYLOAD_EDIT_DATES -> {
                val cleared = ctx.copy(startDate = null, endDate = null, idempotencyKey = null)
                ctx.idempotencyKey?.let { bookingOperationService.cancel(it) }
                save(chatId, DialogState.SELECT_START_DATE, cleared)
                listOf(BotAction.SendMessage(chatId, Messages.SELECT_START_DATE, startDateKeyboard()))
            }

            RentalConfirmKeyboard.PAYLOAD_CONFIRM -> confirm(update, ctx)

            else -> emptyList()
        }
    }

    private fun confirm(update: BotUpdate, ctx: RentalContext): List<BotAction> {
        val chatId = update.chatId
        val telegramId = telegramId(update)
        val motorcycleId = ctx.motorcycleId ?: return resetToStart(chatId, Messages.MOTORCYCLE_UNAVAILABLE)
        val start = ctx.startDate ?: return resetToStart(chatId, Messages.SELECT_START_DATE)
        val end = ctx.endDate ?: return resetToStart(chatId, Messages.SELECT_START_DATE)
        val key = ctx.idempotencyKey ?: bookingOperationService.idempotencyKey(telegramId, motorcycleId, start, end)

        return when (val begin = bookingOperationService.begin(key, telegramId)) {
            is BeginResult.AlreadyDone -> {
                dialogStateService.reset(chatId)
                listOf(BotAction.SendMessage(chatId, Messages.BOOKING_DUPLICATE, MainMenuKeyboard.build()))
            }

            is BeginResult.InProgress -> {
                dialogStateService.reset(chatId)
                listOf(BotAction.SendMessage(chatId, Messages.BOOKING_IN_PROGRESS, MainMenuKeyboard.build()))
            }

            is BeginResult.Proceed -> {
                val linked = userService.findLinkedCustomer(telegramId)
                if (linked == null) {
                    save(chatId, DialogState.WAITING_FOR_CONTACT, ctx.copy(idempotencyKey = key))
                    listOf(BotAction.SendMessage(chatId, Messages.CONTACT_PROMPT, ContactRequestKeyboard.build()))
                } else {
                    finishBooking(update, ctx, key, linked.id)
                }
            }
        }
    }

    private fun handleContact(update: BotUpdate): List<BotAction> {
        val chatId = update.chatId
        val raw = update.contactPhone ?: update.text
        if (raw.isNullOrBlank()) {
            return listOf(BotAction.SendMessage(chatId, Messages.CONTACT_PROMPT, ContactRequestKeyboard.build()))
        }
        val phone = PhoneNumber.normalize(raw)
        if (phone == null) {
            return listOf(BotAction.SendMessage(chatId, Messages.INVALID_PHONE, ContactRequestKeyboard.build()))
        }
        val telegramId = telegramId(update)
        val ctx = context(chatId)
        val customer = userService.resolveCustomer(
            telegramId,
            update.firstName ?: "",
            update.lastName ?: "",
            phone,
        )
        val key = ctx.idempotencyKey ?: bookingOperationService.idempotencyKey(
            telegramId,
            ctx.motorcycleId ?: "",
            ctx.startDate ?: LocalDate.now(),
            ctx.endDate ?: LocalDate.now(),
        )
        return finishBooking(update, ctx.copy(customerId = customer.id), key, customer.id)
    }

    private fun finishBooking(update: BotUpdate, ctx: RentalContext, key: String, customerId: String): List<BotAction> {
        val chatId = update.chatId
        val motorcycleId = ctx.motorcycleId ?: return resetToStart(chatId, Messages.MOTORCYCLE_UNAVAILABLE)
        val start = ctx.startDate ?: return resetToStart(chatId, Messages.SELECT_START_DATE)
        val end = ctx.endDate ?: return resetToStart(chatId, Messages.SELECT_START_DATE)

        return try {
            val booking = bookingService.book(customerId, motorcycleId, start, end)
            bookingOperationService.markDone(key, booking.id)
            dialogStateService.reset(chatId)
            listOf(
                BotAction.SendMessage(chatId, Messages.bookingResultMessage(booking.number, booking.totalPrice), MainMenuKeyboard.build())
            )
        } catch (e: BookingConflictException) {
            bookingOperationService.markFailed(key)
            resetToStart(chatId, Messages.BOOKING_UNAVAILABLE)
        }
    }

    private fun resetToStart(chatId: Long, message: String): List<BotAction> {
        val cleared = RentalContext()
        save(chatId, DialogState.SELECT_START_DATE, cleared)
        return listOf(BotAction.SendMessage(chatId, message, startDateKeyboard()))
    }

    private fun rePromptCatalog(chatId: Long): List<BotAction> =
        listOf(BotAction.SendMessage(chatId, Messages.CATALOG, RentalCatalogKeyboard.buildCatalog(catalogService.getPage(0))))

    private fun rePromptCalendar(chatId: Long, state: DialogState): List<BotAction> =
        listOf(
            BotAction.SendMessage(
                chatId,
                if (state == DialogState.SELECT_START_DATE) Messages.SELECT_START_DATE else Messages.SELECT_END_DATE,
                if (state == DialogState.SELECT_START_DATE) startDateKeyboard() else endDateKeyboard(context(chatId)),
            )
        )

    private fun startDateKeyboard(offset: Long = 0): InlineKeyboardMarkup {
        val month = calendarService.monthForOffset(offset)
        return RentalCalendarKeyboard.build(DialogState.SELECT_START_DATE, month, offset, calendarService.today())
    }

    private fun endDateKeyboard(ctx: RentalContext, offset: Long = 0): InlineKeyboardMarkup {
        val month = calendarService.monthForOffset(offset)
        val minDate = ctx.startDate?.plusDays(1) ?: calendarService.today()
        return RentalCalendarKeyboard.build(DialogState.SELECT_END_DATE, month, offset, minDate)
    }

    private fun context(chatId: Long): RentalContext =
        contextCodec.deserialize(dialogStateService.get(chatId)?.context)

    private fun save(chatId: Long, state: DialogState, context: RentalContext) {
        dialogStateService.set(chatId, state, contextCodec.serialize(context))
    }

    private fun telegramId(update: BotUpdate): Long = update.userTelegramId ?: update.chatId
}
