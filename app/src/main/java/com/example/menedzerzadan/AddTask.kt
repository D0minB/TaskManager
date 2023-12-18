package com.example.menedzerzadan

import android.os.Bundle
import android.text.Editable
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.text.isDigitsOnly

class AddTaskActivity : AppCompatActivity() {

    private lateinit var nameEditText: EditText
    private lateinit var priorityEditText: EditText
    private lateinit var deadlineEditText: EditText
    private lateinit var progressEditText: EditText
    private lateinit var estimatedTimeEditText: EditText

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_task)

        nameEditText = findViewById(R.id.nameEditText)
        priorityEditText = findViewById(R.id.priorityEditText)
        deadlineEditText = findViewById(R.id.deadlineEditText)
        progressEditText = findViewById(R.id.progressEditText)
        estimatedTimeEditText = findViewById(R.id.estimatedTimeEditText)

        val name = intent?.getStringExtra("name") ?: ""
        nameEditText.text = Editable.Factory.getInstance().newEditable(name)

        val priority = intent?.getStringExtra("priority") ?: ""
        priorityEditText.text = Editable.Factory.getInstance().newEditable(priority)

        val deadline = intent?.getStringExtra("deadline") ?: ""
        deadlineEditText.text = Editable.Factory.getInstance().newEditable(deadline)

        val progress = intent?.getIntExtra("progress",0) ?: 0
        if(progress != 0)
            progressEditText.text = Editable.Factory.getInstance().newEditable(progress.toString())
        else
            progressEditText.text = Editable.Factory.getInstance().newEditable("")

        val estimatedTime = intent?.getStringExtra("estimatedTime") ?: ""
        estimatedTimeEditText.text = Editable.Factory.getInstance().newEditable(estimatedTime)

        val saveButton: Button = findViewById(R.id.saveButton)
        saveButton.setOnClickListener { addTask() }
    }

    private fun addTask() {
        val name = nameEditText.text.toString()
        val priority = priorityEditText.text.toString()
        val deadline = deadlineEditText.text.toString()
        val progress = progressEditText.text.toString()
        val estimatedTime = estimatedTimeEditText.text.toString()

        if (name.isNotEmpty() && priority.isNotEmpty() && deadline.isNotEmpty() && progress.isNotEmpty() && progress.isDigitsOnly() && estimatedTime.isNotEmpty()) {

            val task = Task(name, priority, deadline, progress.toInt(), estimatedTime)
            TaskManager.getInstance().updateTask(task, name)

            finish() // Zamyka aktywność po dodaniu zadania
        } else {
            Toast.makeText(this, "Dane niepoprawne", Toast.LENGTH_SHORT).show()
        }
    }
}

