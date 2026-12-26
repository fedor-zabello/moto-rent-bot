package com.motorent.rental.service

import org.springframework.stereotype.Service
import java.time.Clock
import java.time.LocalDate
import java.time.YearMonth
import java.time.temporal.ChronoUnit

/**
 * Local calendar math for the rental date picker. Does not talk to the CRM:
 * availability is checked separately (see spec §3.3). "Today" comes from a
 * [Clock] so tests can fix the current date.
 */
@Service
class RentalCalendarService(
    private val clock: Clock,
) {

    fun today(): LocalDate = LocalDate.now(clock)

    fun shiftMonth(month: YearMonth, offset: Long): YearMonth = month.plusMonths(offset)

    fun monthForOffset(offset: Long): YearMonth = YearMonth.from(today()).plusMonths(offset)

    fun monthOffset(month: YearMonth): Long = ChronoUnit.MONTHS.between(YearMonth.from(today()), month)

    fun isPast(date: LocalDate): Boolean = date.isBefore(today())

    /** Half-open interval `[start, end)`; number of nights between the dates. */
    fun daysBetween(start: LocalDate, end: LocalDate): Long = ChronoUnit.DAYS.between(start, end)
}
