package ru.university.calendar

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.os.Bundle
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.widget.doAfterTextChanged
import androidx.lifecycle.lifecycleScope
import com.google.android.material.button.MaterialButton
import com.google.android.material.checkbox.MaterialCheckBox
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException

class AddEditTaskActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_TASK_ID = "TASK_ID"
        const val EXTRA_DATE = "TASK_DATE"
        private const val NO_TASK = -1
    }

    private val viewModel: TaskViewModel by viewModels {
        TaskViewModelFactory(TaskRepository(AppDatabase.getDatabase(this).taskDao()))
    }

    private val timeFormatter: DateTimeFormatter = DateTimeFormatter.ofPattern("HH:mm")

    private var taskId = NO_TASK

    private lateinit var titleLayout: TextInputLayout
    private lateinit var titleInput: TextInputEditText
    private lateinit var descriptionInput: TextInputEditText
    private lateinit var dateLayout: TextInputLayout
    private lateinit var dateInput: TextInputEditText
    private lateinit var timeInput: TextInputEditText
    private lateinit var doneCheckBox: MaterialCheckBox
    private lateinit var saveButton: MaterialButton

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_add_edit_task)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val bars = insets.getInsets(
                WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.ime()
            )
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom)
            insets
        }

        titleLayout = findViewById(R.id.titleLayout)
        titleInput = findViewById(R.id.titleInput)
        descriptionInput = findViewById(R.id.descriptionInput)
        dateLayout = findViewById(R.id.dateLayout)
        dateInput = findViewById(R.id.dateInput)
        timeInput = findViewById(R.id.timeInput)
        doneCheckBox = findViewById(R.id.doneCheckBox)
        saveButton = findViewById(R.id.saveButton)

        // Есть id в Intent, значит режим редактирования, иначе создание
        taskId = intent.getIntExtra(EXTRA_TASK_ID, NO_TASK)
        val isEditMode = taskId != NO_TASK

        findViewById<TextView>(R.id.screenTitle).setText(
            if (isEditMode) R.string.edit_task_title else R.string.add_task_title
        )

        titleInput.doAfterTextChanged { titleLayout.error = null }
        dateInput.setOnClickListener { showDatePicker() }
        timeInput.setOnClickListener { showTimePicker() }
        saveButton.setOnClickListener { saveTask() }

        // Заполняем поля только при первом создании экрана, а не после поворота:
        // при повороте Android сам восстановит то, что пользователь уже ввёл
        if (savedInstanceState == null) {
            if (isEditMode) {
                loadTask()
            } else {
                // Если форму открыли из календаря, подставляем выбранный там день
                val presetDate = intent.getStringExtra(EXTRA_DATE)
                dateInput.setText(
                    if (presetDate != null) DateConverter.isoToUi(presetDate)
                    else DateConverter.formatForUi(LocalDate.now())
                )
            }
        }
    }

    private fun loadTask() {
        lifecycleScope.launch {
            val task = viewModel.getTaskById(taskId)
            if (task == null) {
                finish()
                return@launch
            }
            titleInput.setText(task.title)
            descriptionInput.setText(task.description)
            dateInput.setText(DateConverter.isoToUi(task.date))
            timeInput.setText(task.time)
            doneCheckBox.isChecked = task.isDone
        }
    }

    private fun showDatePicker() {
        val current = DateConverter.parseUi(dateInput.text.toString()) ?: LocalDate.now()
        DatePickerDialog(
            this,
            { _, year, month, dayOfMonth ->
                // В DatePickerDialog месяцы считаются с нуля: январь = 0
                val picked = LocalDate.of(year, month + 1, dayOfMonth)
                dateInput.setText(DateConverter.formatForUi(picked))
                dateLayout.error = null
            },
            current.year,
            current.monthValue - 1,
            current.dayOfMonth
        ).show()
    }

    private fun showTimePicker() {
        val current = try {
            LocalTime.parse(timeInput.text.toString())
        } catch (e: DateTimeParseException) {
            LocalTime.now()
        }
        TimePickerDialog(
            this,
            { _, hour, minute ->
                timeInput.setText(LocalTime.of(hour, minute).format(timeFormatter))
            },
            current.hour,
            current.minute,
            true // is24HourView: 24-часовой формат вместо AM/PM
        ).show()
    }

    private fun saveTask() {
        val title = titleInput.text.toString().trim()
        val description = descriptionInput.text.toString().trim()
        val time = timeInput.text.toString().trim()
        val isoDate = DateConverter.uiToIso(dateInput.text.toString().trim())

        // Валидация: показываем понятные ошибки прямо в полях
        titleLayout.error = if (title.isEmpty()) getString(R.string.error_title_empty) else null
        dateLayout.error = if (isoDate == null) getString(R.string.error_date_invalid) else null
        if (title.isEmpty() || isoDate == null) return

        val task = Task(
            id = if (taskId == NO_TASK) 0 else taskId,
            title = title,
            description = description,
            date = isoDate,
            time = time,
            isDone = doneCheckBox.isChecked
        )

        saveButton.isEnabled = false // защита от двойного нажатия
        lifecycleScope.launch {
            val job = if (taskId == NO_TASK) viewModel.addTask(task) else viewModel.updateTask(task)
            job.join() // ждём, пока задача реально записана в базу
            Toast.makeText(this@AddEditTaskActivity, R.string.task_saved, Toast.LENGTH_SHORT).show()
            finish()
        }
    }
}