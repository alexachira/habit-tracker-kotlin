package com.alexachira.habits

import java.nio.charset.StandardCharsets
import java.nio.file.Files
import java.nio.file.Path
import java.time.LocalDate

class HabitStore(private val file: Path) {
    private val habits = linkedMapOf<String, Habit>()

    fun load() {
        habits.clear()
        if (!Files.exists(file)) return

        Files.readAllLines(file, StandardCharsets.UTF_8).forEach { line ->
            val fields = line.split("\t")
            if (fields.size != 2) return@forEach

            val dates: MutableSet<LocalDate> = if (fields[1].isBlank()) {
                linkedSetOf()
            } else {
                fields[1].split(",").mapTo(linkedSetOf()) { LocalDate.parse(it) }
            }
            val name = unescape(fields[0])
            habits[name.lowercase()] = Habit(name, dates)
        }
    }

    fun save() {
        file.parent?.let { Files.createDirectories(it) }
        val lines = habits.values.map { habit ->
            "${escape(habit.name)}\t${habit.completedDates.sorted().joinToString(",")}"
        }
        Files.write(file, lines, StandardCharsets.UTF_8)
    }

    fun add(name: String): Habit {
        val cleaned = name.trim()
        return habits.getOrPut(cleaned.lowercase()) { Habit(cleaned) }
    }

    fun complete(name: String, date: LocalDate): Boolean {
        val habit = habits[name.lowercase()] ?: return false
        habit.complete(date)
        return true
    }

    fun all(): List<Habit> = habits.values.toList()

    private fun escape(value: String): String =
        value.replace("\\", "\\\\").replace("\t", "\\t").replace("\n", "\\n")

    private fun unescape(value: String): String =
        value.replace("\\n", "\n").replace("\\t", "\t").replace("\\\\", "\\")
}
