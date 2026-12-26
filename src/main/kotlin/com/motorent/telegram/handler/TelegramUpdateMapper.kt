package com.motorent.telegram.handler

import com.motorent.telegram.BotUpdate
import org.telegram.telegrambots.meta.api.objects.Update

/**
 * Adapts the TelegramBots [Update] into our own [BotUpdate] model. The only
 * place that knows the raw Telegram update shape, keeping handlers independent
 * of the update source.
 */
object TelegramUpdateMapper {

    fun toBotUpdate(update: Update): BotUpdate? {
        val callbackQuery = update.callbackQuery
        if (callbackQuery != null) {
            val chatId = callbackQuery.message?.chatId ?: return null
            return BotUpdate(
                chatId = chatId,
                userTelegramId = callbackQuery.from?.id,
                callbackQueryId = callbackQuery.id,
                callbackData = callbackQuery.data,
            )
        }

        val message = update.message
        if (message != null && message.hasText()) {
            return BotUpdate(
                chatId = message.chatId,
                userTelegramId = message.from?.id,
                text = message.text,
            )
        }
        return null
    }
}
