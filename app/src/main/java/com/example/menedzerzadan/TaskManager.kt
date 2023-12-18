package com.example.menedzerzadan

import java.text.ParseException
import java.text.SimpleDateFormat
import java.util.*

class TaskManager {
    val tasks: MutableList<Task> = mutableListOf()

    fun initialize() {
        val exampleTasks = listOf(
            "Przygotowanie do egzaminu z matematyki",
            "Napisanie eseju z historii sztuki",
            "Przygotowanie prezentacji z biologii",
            "Rozwiązanie zadań z chemii organicznej",
            "Nauka do testu z psychologii społecznej",
            "Analiza literatury z zakresu filozofii",
            "Przygotowanie do prezentacji z języka obcego",
            "Rozwiązanie problemów z programowania",
            "Nauka do egzaminu z anatomii",
            "Odczytanie artykułów naukowych z zakresu fizyki kwantowej",
            "Przygotowanie do seminariów z ekonomii",
            "Analiza przypadku w dziedzinie zarządzania projektami",
            "Praca nad projektem z informatyki",
            "Przygotowanie do debat studenckich",
            "Odczytanie lektury z psychologii klinicznej"
        )

        // Dodawanie przykładowych zadań z losowymi datami od jutra do + 10 dni
        exampleTasks.forEachIndexed { index, taskName ->
            val calendar = Calendar.getInstance()
            calendar.add(Calendar.DAY_OF_MONTH, (0..10).random()) // Dodaj odpowiednią liczbę dni, aby uzyskać datę od jutra do najbliższego miesiąca
            val randomDate = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(calendar.time)

            getInstance().addTask(Task(taskName, (0..3).random().toString(), randomDate, (0..10).random() * 10, "1 godzina"))
        }
    }

    private fun addTask(task: Task) {
        tasks.add(task)
    }

    fun updateTask(task: Task, name: String) {
        val index = getInstance().tasks.indexOfFirst { task -> task.name == name }
        if (index != -1) {
            getInstance().tasks[index] = task
        }
        else
        {
            getInstance().addTask(task)
        }
    }

    fun sortTasksByDeadline() {
        tasks.sortBy { it.deadline }
    }

    fun removePastDueTasks() {
        val calendar = Calendar.getInstance()
        calendar.time = Date()
        calendar.add(Calendar.DAY_OF_YEAR, 1) // Dodaj jeden dzień do aktualnej daty

        tasks.removeAll { task ->
            try {
                val taskDate = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).parse(task.deadline)
                taskDate.before(calendar.time)
            } catch (e: ParseException) {
                // Obsługa błędów parsowania daty
                false
            }
        }
    }

    fun countTasksRemainingUntilEndOfWeek(): Int {
        val currentDate = Calendar.getInstance()
        val endOfWeek = Calendar.getInstance()
        endOfWeek.set(Calendar.DAY_OF_WEEK, endOfWeek.getActualMaximum(Calendar.DAY_OF_WEEK))
        endOfWeek.add(Calendar.DAY_OF_YEAR, 1)
        endOfWeek.set(Calendar.HOUR_OF_DAY, 23)
        endOfWeek.set(Calendar.MINUTE, 59)
        endOfWeek.set(Calendar.SECOND, 59)
        endOfWeek.set(Calendar.MILLISECOND, 999)

        val endOfWeekTime = endOfWeek.timeInMillis

        return tasks.count { task ->
            try {
                val taskDate = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).parse(task.deadline)?.time ?: currentDate.timeInMillis
                val isInCurrentWeek = taskDate <= endOfWeekTime && taskDate >= currentDate.timeInMillis

                isInCurrentWeek
            } catch (e: Exception) {
                // Obsługa błędów parsowania daty
                false
            }
        }
    }

    companion object {
        private var instance: TaskManager? = null

        fun getInstance(): TaskManager {
            if (instance == null) {
                instance = TaskManager()
            }
            return instance!!
        }
    }
}