package com.motorent.telegram.keyboard

import org.telegram.telegrambots.meta.api.objects.replykeyboard.ReplyKeyboardMarkup
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.KeyboardButton
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.KeyboardRow

object MainMenuKeyboard {

    const val RENT = "Арендовать мотоцикл"
    const val PARTNER = "Предложить свой мотоцикл"
    const val LEGAL = "Юридическая информация"
    const val CONTACT = "Связаться с нами"

    val buttons: List<String> = listOf(RENT, PARTNER, LEGAL, CONTACT)

    fun build(): ReplyKeyboardMarkup {
        val markup = ReplyKeyboardMarkup()
        val rows = buttons.map { label ->
            val button = KeyboardButton()
            button.text = label
            val row = KeyboardRow()
            row.add(button)
            row
        }
        markup.keyboard = rows
        markup.resizeKeyboard = true
        return markup
    }
}
