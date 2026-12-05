package ru.university.calendar

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.floatingactionbutton.FloatingActionButton

class MainActivity : AppCompatActivity() {

    private val tag = "Lifecycle"
    private lateinit var adapter: TaskAdapter

    private val viewModel: TaskViewModel by viewModels {
        TaskViewModelFactory(TaskRepository(AppDatabase.getDatabase(this).taskDao()))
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

        val recyclerView: RecyclerView = findViewById(R.id.tasksRecyclerView)
        adapter = TaskAdapter(emptyList()) { task ->
            // Клик по карточке: открываем ту же форму, но с id задачи (режим редактирования)
            val intent = Intent(this, AddEditTaskActivity::class.java)
            intent.putExtra(AddEditTaskActivity.EXTRA_TASK_ID, task.id)
            startActivity(intent)
        }
        recyclerView.adapter = adapter

        setupSwipeToDelete(recyclerView)

        viewModel.tasks.observe(this) { tasks ->
            adapter.updateTasks(tasks)
            Log.d("TaskViewModel", "Список обновлён, задач: ${tasks.size}")
        }

        val addTaskFab = findViewById<FloatingActionButton>(R.id.addTaskFab)
        addTaskFab.setOnClickListener {
            // Кнопка «+»: форма без id (режим создания)
            startActivity(Intent(this, AddEditTaskActivity::class.java))
        }

        Log.d(tag, "onCreate")
    }

    private fun setupSwipeToDelete(list: RecyclerView) {
        val callback = object : ItemTouchHelper.SimpleCallback(
            0,
            ItemTouchHelper.LEFT or ItemTouchHelper.RIGHT
        ) {
            // Перетаскивание карточек нам не нужно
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
        val task = adapter.getTaskAt(position)
        MaterialAlertDialogBuilder(this)
            .setTitle(R.string.delete_dialog_title)
            .setMessage(getString(R.string.delete_dialog_message, task.title))
            .setPositiveButton(R.string.delete_confirm) { _, _ ->
                viewModel.deleteTask(task)
                Toast.makeText(this, R.string.task_deleted, Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton(R.string.delete_cancel) { _, _ ->
                // Отказ: возвращаем смахнутую карточку на место
                adapter.notifyItemChanged(position)
            }
            .setOnCancelListener {
                // Диалог закрыли кнопкой «Назад» или нажатием мимо: тоже возвращаем карточку
                adapter.notifyItemChanged(position)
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