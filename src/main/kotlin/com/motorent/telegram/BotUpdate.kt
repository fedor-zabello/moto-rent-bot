package com.motorent.telegram

/**
 * Our own representation of an incoming update, decoupled from the TelegramBots
 * `Update` type so that the handler does not depend on a specific update source
 * (long polling vs webhook).
 */
data class BotUpdate(
    val chatId: Long,
    val userTelegramId: Long? = null,
    val text: String? = null,
    val callbackQueryId: String? = null,
    val callbackData: String? = null,
    val firstName: String? = null,
    val lastName: String? = null,
    val contactPhone: String? = null,
)
