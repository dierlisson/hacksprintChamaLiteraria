package com.g6hacksprint.chamaliteraria.ui.calendar

import java.time.LocalDate
import java.time.YearMonth

data class CalendarDay(
    val day: Int,
    val isRead: Boolean = false,
    val isFlameOn: Boolean = false,
    val isEstimatedFinish: Boolean = false
)

/**
 * Células do mês, com a semana começando no domingo.
 * Os `null` do início são os espaços antes do dia 1.
 */
fun buildMonthDays(
    month: YearMonth,
    readDays: Set<Long>,
    flameDays: Set<Long>,
    forecast: LocalDate?
): List<CalendarDay?> {
    // Domingo = 0. DayOfWeek.value vai de 1 (segunda) a 7 (domingo).
    val emptyDays = month.atDay(1).dayOfWeek.value % 7
    return List<CalendarDay?>(emptyDays) { null } + (1..month.lengthOfMonth()).map { day ->
        val date = month.atDay(day)
        CalendarDay(
            day = day,
            isRead = date.toEpochDay() in readDays,
            isFlameOn = date.toEpochDay() in flameDays,
            isEstimatedFinish = date == forecast
        )
    }
}
