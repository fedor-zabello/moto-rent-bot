package com.motorent.telegram.keyboard

import com.motorent.rental.service.CatalogPage
import com.motorent.telegram.state.DialogState
import org.telegram.telegrambots.meta.api.objects.replykeyboard.InlineKeyboardMarkup
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.InlineKeyboardButton

/**
 * Inline keyboards for the rental catalog. Callback data uses the
 * `SELECT_MOTORCYCLE:...` prefix, compatible with [CallbackValidator]-style
 * validation.
 */
object RentalCatalogKeyboard {

    const val PAYLOAD_PAGE = "page"
    const val PAYLOAD_CANCEL = "cancel"
    const val PAYLOAD_SELECT_DATES = "select-dates"

    fun buildCatalog(page: CatalogPage): InlineKeyboardMarkup {
        val rows = mutableListOf<List<InlineKeyboardButton>>()
        page.items.forEach { motorcycle ->
            rows.add(
                listOf(
                    button(
                        "${motorcycle.name} — ${motorcycle.pricePerDay.toPlainString()} ₽/сутки",
                        "${DialogState.SELECT_MOTORCYCLE.name}:${motorcycle.id}",
                    )
                )
            )
        }

        val nav = mutableListOf<InlineKeyboardButton>()
        if (page.hasPrevious) {
            nav.add(button("◀", "${DialogState.SELECT_MOTORCYCLE.name}:$PAYLOAD_PAGE:${page.page - 1}"))
        }
        nav.add(button("Отмена", "${DialogState.SELECT_MOTORCYCLE.name}:$PAYLOAD_CANCEL"))
        if (page.hasNext) {
            nav.add(button("▶", "${DialogState.SELECT_MOTORCYCLE.name}:$PAYLOAD_PAGE:${page.page + 1}"))
        }
        rows.add(nav)

        return InlineKeyboardMarkup(rows)
    }

    fun buildCard(): InlineKeyboardMarkup = InlineKeyboardMarkup(
        listOf(
            listOf(button("Выбрать даты", "${DialogState.SELECT_MOTORCYCLE.name}:$PAYLOAD_SELECT_DATES")),
            listOf(button("Назад к списку", "${DialogState.SELECT_MOTORCYCLE.name}:$PAYLOAD_PAGE:0")),
            listOf(button("Отмена", "${DialogState.SELECT_MOTORCYCLE.name}:$PAYLOAD_CANCEL")),
        )
    )

    private fun button(text: String, callbackData: String): InlineKeyboardButton =
        InlineKeyboardButton().apply {
            this.text = text
            this.callbackData = callbackData
        }
}
