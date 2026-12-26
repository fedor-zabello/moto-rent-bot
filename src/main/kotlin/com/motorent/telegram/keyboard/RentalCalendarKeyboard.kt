package com.motorent.telegram.keyboard

import com.motorent.telegram.state.DialogState
import org.telegram.telegrambots.meta.api.objects.replykeyboard.InlineKeyboardMarkup
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.InlineKeyboardButton
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.TextStyle
import java.util.Locale

/**
 * Inline keyboard for the rental date picker. Every button carries a valid
 * callback (Telegram rejects inline buttons without `callback_data`/`url`), so
 * past dates and alignment cells use the `past`/`noop` payloads that the
 * scenario handler treats as non-selecting.
 */
object RentalCalendarKeyboard {

    const val PAYLOAD_MONTH = "month"
    const val PAYLOAD_RESET = "reset"
    const val PAYLOAD_PAST = "past"
    const val PAYLOAD_NOOP = "noop"

    private val weekdayLabels: List<String> = DayOfWeek.entries.map {
        it.getDisplayName(TextStyle.SHORT, Locale("ru")).uppercase(Locale("ru"))
    }

    fun build(
        state: DialogState,
        yearMonth: YearMonth,
        offset: Long,
        minDate: LocalDate,
    ): InlineKeyboardMarkup {
        val rows = mutableListOf<List<InlineKeyboardButton>>()
        val prefix = state.name

        rows.add(
            listOf(
                button("◀", "$prefix:$PAYLOAD_MONTH:${offset - 1}"),
                button("${yearMonth.month.getDisplayName(TextStyle.FULL, Locale("ru"))} ${yearMonth.year}", "$prefix:$PAYLOAD_NOOP"),
                button("▶", "$prefix:$PAYLOAD_MONTH:${offset + 1}"),
            )
        )

        rows.add(weekdayLabels.map { button(it, "$prefix:$PAYLOAD_NOOP") })

        val firstDayOfWeekOffset = yearMonth.atDay(1).dayOfWeek.value - 1
        val cells = mutableListOf<InlineKeyboardButton>()
        repeat(firstDayOfWeekOffset) { cells.add(button(" ", "$prefix:$PAYLOAD_NOOP")) }
        for (day in 1..yearMonth.lengthOfMonth()) {
            val date = yearMonth.atDay(day)
            val callbackData = if (date.isBefore(minDate)) "$prefix:$PAYLOAD_PAST" else "$prefix:$date"
            cells.add(button(day.toString(), callbackData))
        }
        while (cells.size % 7 != 0) {
            cells.add(button(" ", "$prefix:$PAYLOAD_NOOP"))
        }
        cells.chunked(7).forEach { rows.add(it) }

        rows.add(listOf(button("Сбросить", "$prefix:$PAYLOAD_RESET")))

        return InlineKeyboardMarkup(rows)
    }

    private fun button(text: String, callbackData: String): InlineKeyboardButton =
        InlineKeyboardButton().apply {
            this.text = text
            this.callbackData = callbackData
        }
}
