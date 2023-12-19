package com.example.menedzerzadan

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.*


class TaskManager(context: Context) {
    private val taskDao = TaskDatabase.getDatabase(context).taskDao()

    fun initialize() {
        runBlocking {
            withContext(Dispatchers.IO) {

                if(taskDao.getAllTasks().isEmpty())
                {
                    val exampleTasks = listOf(
                        "Przygotowanie do egzaminu z matematyki",
                        "Przygotowanie prezentacji z biologii",
                        "Rozwiązanie zadań z chemii organicznej",
                        "Nauka do testu z psychologii społecznej",
                        "Przygotowanie do prezentacji z języka obcego",
                        "Rozwiązanie problemów z programowania",
                        "Nauka do egzaminu z anatomii",
                        "Przygotowanie do seminariów z ekonomii",
                        "Praca nad projektem z informatyki",
                    )

                    // Dodawanie przykładowych zadań z losowymi datami od jutra do + 5 dni
                    exampleTasks.forEachIndexed { _, taskName ->
                        val calendar = Calendar.getInstance()
                        calendar.add(Calendar.DAY_OF_MONTH,
                            (0..5).random()) // Dodaj odpowiednią liczbę dni, aby uzyskać datę od jutra do najbliższego miesiąca
                        val randomDate =
                            SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(calendar.time)

                        taskDao.insertTask(Task(name = taskName,
                            priority = (0..3).random().toString(),
                            deadline = randomDate,
                            progress = (0..100).random(),
                            estimatedTime = (2..15).random().toString() + "h"))
                    }
                }

            }
        }
    }

    fun getAllTasks(): List<Task> {
        return taskDao.getAllTasks()
    }

    fun removeTask(task: Task){
        taskDao.deleteTask(task)
    }

    fun addTask(task: Task) {
        runBlocking {
            withContext(Dispatchers.IO) {
                taskDao.insertTask(task)
            }
        }
    }

    fun getTask(id: Long): Task {
        return taskDao.getTask(id)
    }

    companion object {
        @Volatile
        private var instance: TaskManager? = null

        fun getInstance(context: Context): TaskManager {
            return instance ?: synchronized(this) {
                instance ?: TaskManager(context.applicationContext).also { instance = it }
            }
        }
    }

}