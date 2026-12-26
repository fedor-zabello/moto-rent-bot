package com.motorent.telegram.handler

import com.motorent.telegram.BotAction
import com.motorent.telegram.BotUpdate
import com.motorent.telegram.keyboard.MainMenuKeyboard
import com.motorent.telegram.message.Messages
import com.motorent.telegram.state.DialogStateService
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Component

@Component
class TelegramUpdateHandler(
    private val dialogStateService: DialogStateService,
) : UpdateHandler {

    private val log = LoggerFactory.getLogger(TelegramUpdateHandler::class.java)

    override fun handle(update: BotUpdate): List<BotAction> {
        return try {
            when {
                update.callbackData != null -> handleCallback(update)
                update.text == "/start" -> start(update)
                update.text == Messages.CANCEL -> cancel(update)
                else -> handleText(update)
            }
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

    private fun handleCallback(update: BotUpdate): List<BotAction> {
        val callbackQueryId = update.callbackQueryId ?: return emptyList()
        val currentState = dialogStateService.getState(update.chatId)

        if (!CallbackValidator.isValid(update.callbackData, currentState)) {
            dialogStateService.reset(update.chatId)
            return listOf(
                BotAction.AnswerCallback(callbackQueryId, Messages.STALE_CALLBACK),
                BotAction.SendMessage(update.chatId, Messages.STALE_CALLBACK, MainMenuKeyboard.build()),
            )
        }

        return listOf(
            BotAction.AnswerCallback(callbackQueryId),
            BotAction.SendMessage(update.chatId, Messages.NOT_IMPLEMENTED),
        )
    }

    private fun handleText(update: BotUpdate): List<BotAction> {
        val text = update.text ?: return emptyList()
        return when (text) {
            MainMenuKeyboard.RENT,
            MainMenuKeyboard.PARTNER,
            MainMenuKeyboard.LEGAL,
            MainMenuKeyboard.CONTACT,
            -> listOf(BotAction.SendMessage(update.chatId, Messages.NOT_IMPLEMENTED, MainMenuKeyboard.build()))

            else -> listOf(BotAction.SendMessage(update.chatId, Messages.MAIN_MENU, MainMenuKeyboard.build()))
        }
    }
}
