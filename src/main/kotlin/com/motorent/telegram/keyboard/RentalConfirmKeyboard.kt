package com.motorent.telegram.keyboard

import com.motorent.telegram.state.DialogState
import org.telegram.telegrambots.meta.api.objects.replykeyboard.InlineKeyboardMarkup
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.InlineKeyboardButton

/**
 * Confirmation keyboard shown together with the price estimate.
 */
object RentalConfirmKeyboard {

    const val PAYLOAD_CONFIRM = "confirm"
    const val PAYLOAD_EDIT_DATES = "edit-dates"
    const val PAYLOAD_CANCEL = "cancel"

    fun build(): InlineKeyboardMarkup = InlineKeyboardMarkup(
        listOf(
            listOf(button("Подтвердить", "${DialogState.CONFIRM_BOOKING.name}:$PAYLOAD_CONFIRM")),
            listOf(button("Изменить даты", "${DialogState.CONFIRM_BOOKING.name}:$PAYLOAD_EDIT_DATES")),
            listOf(button("Отмена", "${DialogState.CONFIRM_BOOKING.name}:$PAYLOAD_CANCEL")),
        )
    )

    private fun button(text: String, callbackData: String): InlineKeyboardButton =
        InlineKeyboardButton().apply {
            this.text = text
            this.callbackData = callbackData
        }
}
