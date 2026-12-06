package ru.university.calendar

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.util.Log
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.floatingactionbutton.FloatingActionButton
import java.time.LocalDate
import java.time.YearMonth

class MainActivity : AppCompatActivity() {

    private val tag = "Lifecycle"

    private lateinit var taskAdapter: TaskAdapter
    private lateinit var calendarAdapter: CalendarAdapter
    private lateinit var monthTitle: TextView
    private lateinit var selectedDateLabel: TextView

    // Последние известные значения: из них собирается сетка календаря
    private var visibleMonth: YearMonth = YearMonth.now()
    private var selectedDate: LocalDate = LocalDate.now()
    private var taskCounts: Map<String, Int> = emptyMap()

    private val viewModel: TaskViewModel by viewModels {
        TaskViewModelFactory(TaskRepository(AppDatabase.getDatabase(this).taskDao()))
    }

    // Окно системного запроса разрешения; результат приходит в лямбду
    private val notificationPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
            if (!granted) {
                Toast.makeText(this, R.string.notification_permission_denied, Toast.LENGTH_LONG)
                    .show()
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        monthTitle = findViewById(R.id.monthTitle)
        selectedDateLabel = findViewById(R.id.selectedDateLabel)

        setupCalendar()
        setupTaskList()

        val addTaskFab = findViewById<FloatingActionButton>(R.id.addTaskFab)
        addTaskFab.setOnClickListener {
            // Кнопка «+»: новая задача сразу на выбранный в календаре день
            val intent = Intent(this, AddEditTaskActivity::class.java)
            intent.putExtra(AddEditTaskActivity.EXTRA_DATE, selectedDate.toString())
            startActivity(intent)
        }

        requestNotificationPermission()

        Log.d(tag, "onCreate")
    }

    // Нужно только на Android 13+; на более старых версиях разрешение выдаётся автоматически
    private fun requestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
            != PackageManager.PERMISSION_GRANTED
        ) {
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    private fun setupCalendar() {
        calendarAdapter = CalendarAdapter { date -> viewModel.selectDate(date) }
        findViewById<RecyclerView>(R.id.calendarRecyclerView).adapter = calendarAdapter

        findViewById<TextView>(R.id.prevMonthButton).setOnClickListener {
            viewModel.showPreviousMonth()
        }
        findViewById<TextView>(R.id.nextMonthButton).setOnClickListener {
            viewModel.showNextMonth()
        }

        viewModel.visibleMonth.observe(this) { month ->
            visibleMonth = month
            renderCalendar()
        }
        viewModel.selectedDate.observe(this) { date ->
            selectedDate = date
            selectedDateLabel.text =
                getString(R.string.tasks_for_date, DateConverter.formatForUi(date))
            renderCalendar()
        }
        viewModel.taskCountsForVisibleMonth.observe(this) { counts ->
            taskCounts = counts
            renderCalendar()
        }
    }

    private fun renderCalendar() {
        monthTitle.text = DateConverter.monthTitle(visibleMonth)
        calendarAdapter.submitDays(buildMonthDays(visibleMonth, selectedDate, taskCounts))
    }

    private fun setupTaskList() {
        val recyclerView: RecyclerView = findViewById(R.id.tasksRecyclerView)
        taskAdapter = TaskAdapter(emptyList()) { task ->
            // Клик по карточке: открываем форму в режиме редактирования
            val intent = Intent(this, AddEditTaskActivity::class.java)
            intent.putExtra(AddEditTaskActivity.EXTRA_TASK_ID, task.id)
            startActivity(intent)
        }
        recyclerView.adapter = taskAdapter

        setupSwipeToDelete(recyclerView)

        viewModel.tasksForSelectedDate.observe(this) { tasks ->
            taskAdapter.updateTasks(tasks)
            Log.d("TaskViewModel", "Задач на выбранный день: ${tasks.size}")
        }
    }

    private fun setupSwipeToDelete(list: RecyclerView) {
        val callback = object : ItemTouchHelper.SimpleCallback(
            0,
            ItemTouchHelper.LEFT or ItemTouchHelper.RIGHT
        ) {
            override fun onMove(
                rv: RecyclerView,
                viewHolder: RecyclerView.ViewHolder,
                target: RecyclerView.ViewHolder
            ): Boolean = false

            override fun onSwiped(viewHolder: RecyclerView.ViewHolder, direction: Int) {
                val position = viewHolder.bindingAdapterPosition
                if (position != RecyclerView.NO_POSITION) {
                    confirmDelete(position)
                }
            }
        }
        ItemTouchHelper(callback).attachToRecyclerView(list)
    }

    private fun confirmDelete(position: Int) {
        val task = taskAdapter.getTaskAt(position)
        MaterialAlertDialogBuilder(this)
            .setTitle(R.string.delete_dialog_title)
            .setMessage(getString(R.string.delete_dialog_message, task.title))
            .setPositiveButton(R.string.delete_confirm) { _, _ ->
                viewModel.deleteTask(task)
                Toast.makeText(this, R.string.task_deleted, Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton(R.string.delete_cancel) { _, _ ->
                taskAdapter.notifyItemChanged(position)
            }
            .setOnCancelListener {
                taskAdapter.notifyItemChanged(position)
            }
            .show()
    }

    override fun onStart() {
        super.onStart()
        Log.d(tag, "onStart")
    }

    override fun onResume() {
        super.onResume()
        Log.d(tag, "onResume")
    }

    override fun onPause() {
        super.onPause()
        Log.d(tag, "onPause")
    }

    override fun onStop() {
        super.onStop()
        Log.d(tag, "onStop")
    }

    override fun onRestart() {
        super.onRestart()
        Log.d(tag, "onRestart")
    }

    override fun onDestroy() {
        super.onDestroy()
        Log.d(tag, "onDestroy")
    }
}