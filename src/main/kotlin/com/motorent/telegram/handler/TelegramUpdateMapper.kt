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
                firstName = callbackQuery.from?.firstName,
                lastName = callbackQuery.from?.lastName,
            )
        }

        val message = update.message ?: return null
        val from = message.from
        if (message.hasText()) {
            return BotUpdate(
                chatId = message.chatId,
                userTelegramId = from?.id,
                text = message.text,
                firstName = from?.firstName,
                lastName = from?.lastName,
                contactPhone = message.contact?.phoneNumber,
            )
        }

        if (message.contact != null) {
            return BotUpdate(
                chatId = message.chatId,
                userTelegramId = from?.id,
                firstName = from?.firstName,
                lastName = from?.lastName,
                contactPhone = message.contact.phoneNumber,
            )
        }
        return null
    }
}
