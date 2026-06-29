package com.alexachira.habits

import java.time.LocalDate

data class Habit(
    val name: String,
    val completedDates: MutableSet<LocalDate> = linkedSetOf()
) {
    fun complete(date: LocalDate) {
        completedDates.add(date)
    }

    fun currentStreak(today: LocalDate = LocalDate.now()): Int {
        var cursor = today
        var streak = 0
        while (completedDates.contains(cursor)) {
            streak += 1
            cursor = cursor.minusDays(1)
        }
        return streak
    }
}
