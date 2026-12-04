package com.g6hacksprint.chamaliteraria.ui.calendar

data class CalendarDay(
    val day: Int,
    val isRead: Boolean = false,
    val isFlameOn: Boolean = false,
    val isEstimatedFinish: Boolean = false
)
