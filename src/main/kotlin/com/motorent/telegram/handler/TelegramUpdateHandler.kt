package com.motorent.telegram.handler

import com.motorent.telegram.BotAction
import com.motorent.telegram.BotUpdate
import com.motorent.telegram.keyboard.MainMenuKeyboard
import com.motorent.telegram.message.Messages
import com.motorent.telegram.state.DialogState
import com.motorent.telegram.state.DialogStateService
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Component

@Component
class TelegramUpdateHandler(
    private val dialogStateService: DialogStateService,
    private val rentalScenarioHandler: RentalScenarioHandler,
) : UpdateHandler {

    private val log = LoggerFactory.getLogger(TelegramUpdateHandler::class.java)

    override fun handle(update: BotUpdate): List<BotAction> {
        return try {
            val from = dialogStateService.getState(update.chatId)
            val actions = when {
                update.callbackData != null -> handleCallback(update, from)
                update.text == "/start" -> start(update)
                update.text == Messages.CANCEL -> {
                    if (from in RENTAL_STATES) rentalScenarioHandler.cancel(update) else cancel(update)
                }

                update.text == MainMenuKeyboard.RENT -> rentalScenarioHandler.start(update)
                from in RENTAL_STATES -> rentalScenarioHandler.handle(update, from)
                else -> handleText(update)
            }
            val to = dialogStateService.getState(update.chatId)
            log.debug("State transition: chatId={} {} -> {}", update.chatId, from, to)
            actions.forEach { log.debug("Outgoing action: {}", it) }
            actions
        } catch (e: Exception) {
            log.warn("Unhandled update", e)
            listOf(BotAction.SendMessage(update.chatId, Messages.ERROR, MainMenuKeyboard.build()))
        }
    }

    private fun start(update: BotUpdate): List<BotAction> {
        dialogStateService.reset(update.chatId)
        return listOf(BotAction.SendMessage(update.chatId, Messages.START, MainMenuKeyboard.build()))
    }

    private fun cancel(update: BotUpdate): List<BotAction> {
        dialogStateService.reset(update.chatId)
        return listOf(BotAction.SendMessage(update.chatId, Messages.CANCELLED, MainMenuKeyboard.build()))
    }

    private fun handleCallback(update: BotUpdate, state: DialogState): List<BotAction> {
        val callbackQueryId = update.callbackQueryId ?: return emptyList()

        if (!CallbackValidator.isValid(update.callbackData, state)) {
            dialogStateService.reset(update.chatId)
            return listOf(
                BotAction.AnswerCallback(callbackQueryId, Messages.STALE_CALLBACK),
                BotAction.SendMessage(update.chatId, Messages.STALE_CALLBACK, MainMenuKeyboard.build()),
            )
        }

        if (state in RENTAL_STATES) {
            return listOf(BotAction.AnswerCallback(callbackQueryId)) + rentalScenarioHandler.handle(update, state)
        }

        return listOf(
            BotAction.AnswerCallback(callbackQueryId),
            BotAction.SendMessage(update.chatId, Messages.NOT_IMPLEMENTED),
        )
    }

    private fun handleText(update: BotUpdate): List<BotAction> {
        val text = update.text ?: return emptyList()
        return when (text) {
            MainMenuKeyboard.PARTNER,
            MainMenuKeyboard.LEGAL,
            MainMenuKeyboard.CONTACT,
            -> listOf(BotAction.SendMessage(update.chatId, Messages.NOT_IMPLEMENTED, MainMenuKeyboard.build()))

            else -> listOf(BotAction.SendMessage(update.chatId, Messages.MAIN_MENU, MainMenuKeyboard.build()))
        }
    }

    companion object {
        private val RENTAL_STATES = setOf(
            DialogState.SELECT_MOTORCYCLE,
            DialogState.SELECT_START_DATE,
            DialogState.SELECT_END_DATE,
            DialogState.CONFIRM_BOOKING,
            DialogState.WAITING_FOR_CONTACT,
            DialogState.BOOKING_COMPLETED,
        )
    }
}
