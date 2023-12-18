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


class MainActivity : AppCompatActivity() {

    private lateinit var listView: ListView
    private lateinit var tasksRemainingTextView: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // example data init
        TaskManager.getInstance().initialize()

        listView = findViewById(R.id.listView)
        tasksRemainingTextView = findViewById(R.id.tasksRemainingTextView)

        // Aktualizowanie listy widoku i liczby zadań pozostałych do końca tygodnia
        updateListView()
        updateTasksRemainingTextView()

        val addTaskButton: Button = findViewById(R.id.addTaskButton)
        addTaskButton.setOnClickListener { openAddTaskActivityNew(it) }

        // Obsluga klikniecia na element listy
        listView.setOnItemClickListener { parent, view, position, id ->
            val selectedTask = TaskManager.getInstance().tasks[position]
            openPreviewActivity(view, selectedTask)
        }

        // Obsluga długiego przytrzymania elementu listy
        listView.setOnItemLongClickListener { parent, view, position, _ ->
            val selectedTask = TaskManager.getInstance().tasks[position]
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
        TaskManager.getInstance().removePastDueTasks()
        // Sortowanie zadań wg deadline
        TaskManager.getInstance().sortTasksByDeadline()

        val taskList: List<SpannableString> = TaskManager.getInstance().tasks.map {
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
        val tasksRemaining = TaskManager.getInstance().countTasksRemainingUntilEndOfWeek()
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
        TaskManager.getInstance().tasks.remove(task)
        updateListView()
        updateTasksRemainingTextView()
    }

}
