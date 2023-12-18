package com.example.menedzerzadan

import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.LayerDrawable
import android.graphics.drawable.RotateDrawable
import android.os.Bundle
import android.text.Editable
import android.view.View
import android.view.inputmethod.EditorInfo
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.FileProvider
import androidx.core.text.isDigitsOnly
import java.io.File
import java.io.FileOutputStream
import java.io.IOException

class PreviewActivity : AppCompatActivity() {

    private lateinit var nameText: TextView
    private lateinit var priorityText: TextView
    private lateinit var deadlineText: TextView
    private lateinit var progressEditText: EditText
    private lateinit var estimatedTimeText: TextView

    private lateinit var name: String
    private lateinit var priority: String
    private lateinit var deadline: String
    private var progressInt = 0
    private lateinit var estimatedTime: String

    private lateinit var editButton: Button
    private lateinit var saveButton: Button
    private lateinit var shareButton: Button

    private lateinit var progressBar: ProgressBar

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_preview)

        nameText = findViewById(R.id.nameText)
        priorityText = findViewById(R.id.priorityText)
        deadlineText = findViewById(R.id.deadlineText)
        progressEditText = findViewById(R.id.progressText)
        progressEditText.maxLines = 1
        estimatedTimeText = findViewById(R.id.estimatedTimeText)

        name = intent?.getStringExtra("name") ?: ""
        nameText.text = name

        priority = intent?.getStringExtra("priority") ?: ""
        priorityText.text = priority

        deadline = intent?.getStringExtra("deadline") ?: ""
        deadlineText.text = deadline

        progressInt = intent?.getIntExtra("progress",0) ?: 0
        if(progressInt != 0)
            progressEditText.text = Editable.Factory.getInstance().newEditable(progressInt.toString())
        else
            progressEditText.text = Editable.Factory.getInstance().newEditable("0")

        progressEditText.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_DONE) {

                val index = TaskManager.getInstance().tasks.indexOfFirst { task -> task.name == name }
                if (index != -1) {
                    TaskManager.getInstance().tasks[index] =
                        Task(name, priority, deadline, progressInt, estimatedTime)
                }

                // Zwróć true, aby zatrzymać dalszą obsługę zdarzenia
                true
            } else {
                false
            }
        }

        estimatedTime = intent?.getStringExtra("estimatedTime") ?: ""
        estimatedTimeText.text = estimatedTime

        editButton = findViewById(R.id.editButton)
        editButton.setOnClickListener { editTask() }

        saveButton = findViewById(R.id.saveButton)
        saveButton.setOnClickListener { saveTask() }

        shareButton = findViewById(R.id.shareButton)
        shareButton.setOnClickListener { shareScreenshot() }

        progressBar = findViewById(R.id.progressBar)
        progressBar.progress = progressInt // Ustaw postęp z zakresu 0-100

        updateProgressBar()
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)

        //if (requestCode == 1 && resultCode == Activity.RESULT_OK) {
            // Pobieramy dodane zadanie z danych z powrotu
            name = data?.getStringExtra("name") ?: ""
            priority = data?.getStringExtra("priority") ?: ""
            deadline = data?.getStringExtra("deadline") ?: ""
            progressInt = data?.getIntExtra("progress",0) ?: 0
            estimatedTime = data?.getStringExtra("estimatedTime") ?: ""

            editTask()

        //}
    }

    private fun editTask() {
        val name = nameText.text.toString()
        val priority = priorityText.text.toString()
        val deadline = deadlineText.text.toString()
        val progress = progressEditText.text.toString()
        val estimatedTime = estimatedTimeText.text.toString()

        if (name.isNotEmpty() && priority.isNotEmpty() && deadline.isNotEmpty() && progress.isNotEmpty() && progress.isDigitsOnly() && estimatedTime.isNotEmpty()) {

            Intent(this, AddTaskActivity::class.java).apply {
                putExtra("name", name)
                putExtra("priority", priority)
                putExtra("deadline", deadline)
                putExtra("progress", progress.toInt())
                putExtra("estimatedTime", estimatedTime)
                startActivity(this)
            }

            finish()
        } else {
            Toast.makeText(this, "Dane niepoprawne", Toast.LENGTH_SHORT).show()
        }
        updateProgressBar()
    }
    private fun saveTask(){
        val progress = progressEditText.text.toString()

        // Zakończ wpisywanie tekstu (schowaj klawiaturę)
        progressEditText.clearFocus()

        progressInt = progress.toInt()

        val task = Task(name, priority, deadline, progress.toInt(), estimatedTime)
        TaskManager.getInstance().updateTask(task, name)

        updateProgressBar()
    }

    private fun shareScreenshot() {
        // Ukrycie przyciskow przed wykonaniem zrzutu ekranu
        editButton.visibility = View.GONE
        saveButton.visibility = View.GONE
        shareButton.visibility = View.GONE

        val rootView: View = window.decorView.rootView
        rootView.isDrawingCacheEnabled = true
        val bitmap: Bitmap = Bitmap.createBitmap(rootView.drawingCache)
        rootView.isDrawingCacheEnabled = false

        // Przywrocenie przyciskow
        editButton.visibility = View.VISIBLE
        saveButton.visibility = View.VISIBLE
        shareButton.visibility = View.VISIBLE

        // Zapisz zrzut ekranu do pliku
        val screenshotFile = saveScreenshot(bitmap)

        // Udostępnij zrzut ekranu
        shareImage(screenshotFile)
    }

    private fun saveScreenshot(bitmap: Bitmap): File {
        val screenshotsDirectory =
            File(externalCacheDir, "Screenshots")

        if (!screenshotsDirectory.exists()) {
            screenshotsDirectory.mkdirs()
        }

        val screenshotFile = File(screenshotsDirectory, "screenshot.png")

        try {
            val stream = FileOutputStream(screenshotFile)
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, stream)
            stream.flush()
            stream.close()
        } catch (e: IOException) {
            e.printStackTrace()
            Toast.makeText(this, "Błąd podczas zapisywania zrzutu ekranu", Toast.LENGTH_SHORT).show()
        }

        return screenshotFile
    }

    private fun shareImage(file: File) {
        val uri = FileProvider.getUriForFile(
            this,
            "com.example.menedzerzadan.fileprovider",
            file
        )

        val shareIntent = Intent(Intent.ACTION_SEND)
        shareIntent.type = "image/png"
        shareIntent.putExtra(Intent.EXTRA_STREAM, uri)
        startActivity(Intent.createChooser(shareIntent, "Udostępnij zrzut ekranu"))
    }

    private fun updateProgressBar() {
        progressBar.progress = progressInt
    }

}

