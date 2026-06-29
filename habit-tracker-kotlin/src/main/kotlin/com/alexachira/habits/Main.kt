package com.alexachira.habits

import java.nio.file.Paths
import java.time.LocalDate
import java.util.Scanner

fun main() {
    val store = HabitStore(Paths.get("data", "habits.tsv"))
    store.load()

    println("Habit Tracker Kotlin")
    printHelp()

    val scanner = Scanner(System.`in`)
    while (true) {
        print("> ")
        if (!scanner.hasNextLine()) break

        val input = scanner.nextLine().trim()
        if (input.isBlank()) continue

        when {
            input.equals("exit", ignoreCase = true) || input.equals("quit", ignoreCase = true) -> {
                store.save()
                println("Saved. Bye.")
                return
            }
            input.equals("help", ignoreCase = true) -> printHelp()
            input.equals("list", ignoreCase = true) -> printHabits(store.all())
            input.equals("summary", ignoreCase = true) -> printSummary(store.all())
            input.startsWith("add ", ignoreCase = true) -> {
                val habit = store.add(input.substringAfter("add ").trim())
                store.save()
                println("Added ${habit.name}.")
            }
            input.startsWith("done ", ignoreCase = true) -> {
                val name = input.substringAfter("done ").trim()
                if (store.complete(name, LocalDate.now())) {
                    store.save()
                    println("Marked $name complete for today.")
                } else {
                    println("No habit named $name.")
                }
            }
            else -> println("Unknown command. Type help.")
        }
    }
}

private fun printHabits(habits: List<Habit>) {
    if (habits.isEmpty()) {
        println("No habits yet.")
        return
    }
    habits.forEach { habit ->
        println("${habit.name}: ${habit.completedDates.size} completions, streak ${habit.currentStreak()} days")
    }
}

private fun printSummary(habits: List<Habit>) {
    val ranked = habits.sortedByDescending { it.currentStreak() }
    if (ranked.isEmpty()) {
        println("No habits yet.")
        return
    }
    ranked.forEachIndexed { index, habit ->
        println("${index + 1}. ${habit.name} - ${habit.currentStreak()} day streak")
    }
}

private fun printHelp() {
    println("Commands: add NAME, done NAME, list, summary, help, exit")
}
