package com.example.menedzerzadan

import android.content.Intent
import android.os.Bundle
import android.text.Spannable
import android.text.SpannableString
import android.text.style.AbsoluteSizeSpan
import android.text.style.StyleSpan
import android.view.View
import android.widget.*
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import java.text.SimpleDateFormat
import java.util.*


class MainActivity : AppCompatActivity() {

    private lateinit var listView: ListView
    private lateinit var tasksRemainingTextView: TextView

    private lateinit var taskDao: TaskDao


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        TaskManager.getInstance(this).initialize()

        taskDao = TaskDatabase.getDatabase(this).taskDao()

        val taskDatabase = TaskDatabase.getDatabase(this)
        taskDao = taskDatabase.taskDao()

        listView = findViewById(R.id.listView)
        tasksRemainingTextView = findViewById(R.id.tasksRemainingTextView)

        // Aktualizowanie listy widoku i liczby zadań pozostałych do końca tygodnia
        updateListView()
        updateTasksRemainingTextView()

        val addTaskButton: Button = findViewById(R.id.addTaskButton)
        addTaskButton.setOnClickListener { openAddTaskActivityNew(it) }

        // Obsluga klikniecia na element listy
        listView.setOnItemClickListener { parent, view, position, id ->
            val selectedTask = TaskManager.getInstance(this).getTask(position.toLong())
            TaskManager.getInstance(this).removeTask(selectedTask)
            openPreviewActivity(view, selectedTask)
        }

        // Obsluga długiego przytrzymania elementu listy
        listView.setOnItemLongClickListener { parent, view, position, _ ->
            val selectedTask = TaskManager.getInstance(this).getTask(position.toLong())
            showConfirmDialog(selectedTask)

            // Zwróć true, aby oznaczyć, że zdarzenie zostało obsłużone
            true
        }


    }

    override fun onResume() {
        super.onResume()
        updateListView()
        updateTasksRemainingTextView()
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        updateListView()
        updateTasksRemainingTextView()
    }

    private fun updateListView() {
        // Usuwanie przeterminowanych zadań
        removePastDueTasks()

        val taskList: List<SpannableString> = TaskManager.getInstance(this).getAllTasks().map {
            val taskTitle = it.name
            val taskInfo = "Priorytet: ${it.priority}\nPostęp: ${it.progress}%\nDeadline: ${it.deadline}"

            val spannable = SpannableString("$taskTitle\n$taskInfo")
            spannable.setSpan(StyleSpan(android.graphics.Typeface.BOLD), 0, taskTitle.length, Spannable.SPAN_INCLUSIVE_INCLUSIVE)
            spannable.setSpan(AbsoluteSizeSpan(24, true), 0, taskTitle.length, Spannable.SPAN_INCLUSIVE_INCLUSIVE)
            spannable
        }

        val adapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, taskList)
        listView.adapter = adapter
    }

    private fun updateTasksRemainingTextView() {
        val tasksRemaining = countTasksRemainingUntilEndOfWeek()
        tasksRemainingTextView.text = "Zadania do końca tygodnia: $tasksRemaining"
    }

    private fun openAddTaskActivityNew(view: View) {
        val intent = Intent(this, AddTaskActivity::class.java)
        startActivityForResult(intent, 1)

    }

    private fun openPreviewActivity(view: View, task: Task) {

        Intent(this, PreviewActivity::class.java).apply {
            putExtra("name", task.name)
            putExtra("priority", task.priority)
            putExtra("deadline", task.deadline)
            putExtra("progress", task.progress)
            putExtra("estimatedTime", task.estimatedTime)
            putExtra("id", task.id)
            startActivity(this)
        }

    }

    private fun showConfirmDialog(task: Task) {
        val builder = AlertDialog.Builder(this)
        builder.setTitle("Potwierdzenie wykonania")
        builder.setMessage("Czy wykonałeś to zadanie?")

        builder.setPositiveButton("Tak") { _, _ ->
            removeTask(task)
        }

        builder.setNegativeButton("Anuluj") { dialog, _ ->
            dialog.dismiss()
        }

        // Pokaż AlertDialog
        builder.show()
    }

    private fun removeTask(task: Task) {
        TaskManager.getInstance(this).removeTask(task)
        updateListView()
        updateTasksRemainingTextView()
    }

    private fun countTasksRemainingUntilEndOfWeek(): Int  {
        var i = 0

        val currentDate = Calendar.getInstance()
        currentDate.add(Calendar.DAY_OF_YEAR, -1)

        val endOfWeek = Calendar.getInstance()
        endOfWeek.set(Calendar.DAY_OF_WEEK, endOfWeek.getActualMaximum(Calendar.DAY_OF_WEEK))
        endOfWeek.add(Calendar.DAY_OF_YEAR, 1)

        val endOfWeekTime = endOfWeek.timeInMillis

        TaskManager.getInstance(this).getAllTasks().map {
            val taskDeadline = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).parse(it.deadline)?.time ?: currentDate.timeInMillis
            val isInCurrentWeek = taskDeadline < endOfWeekTime && taskDeadline > currentDate.timeInMillis

            if (isInCurrentWeek)
                i = i + 1

        }

        return i
    }

    fun removePastDueTasks() {
        val currentDate = Calendar.getInstance()
        currentDate.add(Calendar.DAY_OF_YEAR, -1)

        TaskManager.getInstance(this).getAllTasks().map {
            val taskDeadline = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).parse(it.deadline)?.time ?: currentDate.timeInMillis

            if (taskDeadline <= currentDate.timeInMillis)
                TaskManager.getInstance(this).removeTask(it)

        }
    }


}
