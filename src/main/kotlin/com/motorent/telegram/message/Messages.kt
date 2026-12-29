package com.motorent.telegram.message

import com.motorent.crm.domain.model.Money
import com.motorent.crm.domain.model.Motorcycle

object Messages {
    const val START = "Добро пожаловать в мотопрокат! Выберите действие:"
    const val MAIN_MENU = "Главное меню. Выберите действие:"
    const val CANCEL = "Отменить"
    const val CANCELLED = "Операция отменена."
    const val NOT_IMPLEMENTED = "Этот раздел появится в одном из следующих обновлений."
    const val STALE_CALLBACK = "Запрос устарел. Пожалуйста, начните заново."
    const val ERROR = "Что-то пошло не так. Попробуйте ещё раз."

    // Rental catalog
    const val CATALOG = "Выберите мотоцикл:"
    const val MOTORCYCLE_UNAVAILABLE = "Мотоцикл недоступен. Выберите другой."

    // Rental calendar
    const val SELECT_START_DATE = "Выберите дату начала аренды:"
    const val SELECT_END_DATE = "Выберите дату окончания аренды:"
    const val PAST_DATE = "Прошлые даты недоступны."
    const val END_BEFORE_START = "Дата окончания должна быть позже даты начала."

    // Estimate / confirm
    const val CONFIRM_PROMPT = "Подтвердите бронирование:"

    // Contact
    const val CONTACT_PROMPT = "Поделитесь номером телефона или введите его вручную, чтобы мы могли оформить аренду."
    const val INVALID_PHONE = "Некорректный номер телефона. Введите номер в формате +7XXXXXXXXXX."

    // Booking outcomes
    const val BOOKING_UNAVAILABLE = "Эти даты уже заняты. Выберите другие даты."
    const val BOOKING_DUPLICATE = "Бронирование уже создано ранее."
    const val BOOKING_IN_PROGRESS = "Бронирование уже обрабатывается."

    fun motorcycleCard(motorcycle: Motorcycle): String = buildString {
        appendLine(motorcycle.name)
        motorcycle.description?.takeIf { it.isNotBlank() }?.let { appendLine(it) }
        motorcycle.specs.forEach { (key, value) -> appendLine("• $key: $value") }
        appendLine()
        append("${motorcycle.pricePerDay.toPlainString()} ₽/сутки")
    }

    fun estimateMessage(days: Long, total: Money): String =
        "Количество дней: $days\nИтого: ${total.toPlainString()} ₽"

    fun bookingResultMessage(number: String, total: Money): String =
        "Бронирование №$number создано.\nИтого: ${total.toPlainString()} ₽"
}
