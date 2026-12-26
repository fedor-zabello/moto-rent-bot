package com.motorent.telegram

import org.telegram.telegrambots.meta.api.objects.replykeyboard.ReplyKeyboard

/**
 * Outbound actions produced by the handler. The Telegram bot maps them to
 * actual API calls; the handler itself stays independent of the sending
 * mechanism.
 */
sealed interface BotAction {

    data class SendMessage(
        val chatId: Long,
        val text: String,
        val replyMarkup: ReplyKeyboard? = null,
    ) : BotAction

    data class AnswerCallback(
        val callbackQueryId: String,
        val text: String? = null,
    ) : BotAction
}
