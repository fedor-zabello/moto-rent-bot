package com.motorent.telegram.keyboard

import org.telegram.telegrambots.meta.api.objects.replykeyboard.ReplyKeyboardMarkup
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.KeyboardButton
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.KeyboardRow

/**
 * Reply keyboard asking the user to share their phone number via
 * `request_contact`.
 */
object ContactRequestKeyboard {

    const val SHARE_CONTACT = "Поделиться номером телефона"

    fun build(): ReplyKeyboardMarkup {
        val button = KeyboardButton().apply {
            text = SHARE_CONTACT
            requestContact = true
        }
        val row = KeyboardRow().apply { add(button) }
        return ReplyKeyboardMarkup().apply {
            keyboard = listOf(row)
            resizeKeyboard = true
            oneTimeKeyboard = true
        }
    }
}
