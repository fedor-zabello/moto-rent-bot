package com.motorent.telegram

import com.motorent.telegram.handler.TelegramUpdateMapper
import com.motorent.telegram.handler.UpdateHandler
import org.slf4j.LoggerFactory
import org.telegram.telegrambots.bots.TelegramLongPollingBot
import org.telegram.telegrambots.meta.api.methods.AnswerCallbackQuery
import org.telegram.telegrambots.meta.api.methods.send.SendMessage
import org.telegram.telegrambots.meta.api.objects.Update

/**
 * Long-polling Telegram bot. Receives raw [Update]s, maps them to [BotUpdate],
 * delegates to the [UpdateHandler] and executes the resulting [BotAction]s.
 */
class MotorentTelegramBot(
    botToken: String,
    private val botUsername: String,
    private val updateHandler: UpdateHandler,
) : TelegramLongPollingBot(botToken) {

    private val log = LoggerFactory.getLogger(MotorentTelegramBot::class.java)

    override fun getBotUsername(): String = botUsername

    override fun onUpdateReceived(update: Update) {
        val botUpdate = TelegramUpdateMapper.toBotUpdate(update) ?: return
        log.info(
            "Incoming update: chatId={} type={} callbackData={} text={} contactPhone={}",
            botUpdate.chatId,
            when {
                botUpdate.callbackData != null -> "callback"
                botUpdate.contactPhone != null -> "contact"
                botUpdate.text != null -> "text"
                else -> "other"
            },
            botUpdate.callbackData,
            botUpdate.text,
            maskPhone(botUpdate.contactPhone),
        )
        updateHandler.handle(botUpdate).forEach { execute(it) }
    }

    private fun maskPhone(phone: String?): String = when {
        phone.isNullOrBlank() -> "none"
        phone.length <= 4 -> "***"
        else -> "***" + phone.takeLast(4)
    }

    private fun execute(action: BotAction) {
        try {
            when (action) {
                is BotAction.SendMessage -> execute(
                    SendMessage().apply {
                        chatId = action.chatId.toString()
                        text = action.text
                        replyMarkup = action.replyMarkup
                    }
                )

                is BotAction.AnswerCallback -> execute(
                    AnswerCallbackQuery().apply {
                        callbackQueryId = action.callbackQueryId
                        text = action.text
                    }
                )
            }
        } catch (e: Exception) {
            log.error("Failed to execute action {}", action, e)
        }
    }
}
