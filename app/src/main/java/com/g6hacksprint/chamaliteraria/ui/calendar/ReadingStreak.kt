package com.g6hacksprint.chamaliteraria.ui.calendar


fun calculateReadingStreak(
    days: List<CalendarDay>,
    today: Int
): Int {
    var streak = 0

    val validDays = days.filter {
        it.day < today || (it.day == today && it.isRead)
    }

    for (day in validDays){
        if (day.isRead){
            streak++
        }else{
            streak = 0
        }
    }
    return streak
}