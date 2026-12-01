package com.example.var_02

import android.os.Bundle
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.var_02.databinding.ActivityMainBinding

//databinding.ActivityMainBinding
import com.google.android.material.dialog.MaterialAlertDialogBuilder

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var adapter: TaskAdapter

    private val tasks = mutableListOf(
        Task("Изучить Kotlin"),
        Task("Создать приложение"),
        Task("Выполнить задание"),
        Task("Изучить RecyclerView")
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        adapter = TaskAdapter(tasks) { position ->
            editTask(position)
        }

        binding.recyclerView.layoutManager =
            LinearLayoutManager(this)

        binding.recyclerView.adapter = adapter

        // Добавление элемента через FAB
        binding.fabAdd.setOnClickListener {
            addTask()
        }

        // Сортировка списка
        binding.btnSort.setOnClickListener {
            sortTasks()
        }

        // Удаление элемента свайпом
        setupSwipe()
    }

    // Добавление задачи
    private fun addTask() {

        val input = EditText(this)
        input.hint = "Название задачи"
        input.setSingleLine(true)

        MaterialAlertDialogBuilder(this)
            .setTitle("Новая задача")
            .setView(input)
            .setPositiveButton("Добавить") { _, _ ->

                val title = input.text.toString().trim()

                if (title.isNotEmpty()) {

                    tasks.add(Task(title))

                    adapter.notifyItemInserted(tasks.size - 1)

                    binding.recyclerView.scrollToPosition(
                        tasks.size - 1
                    )

                    Toast.makeText(
                        this,
                        "Задача добавлена",
                        Toast.LENGTH_SHORT
                    ).show()

                } else {

                    Toast.makeText(
                        this,
                        "Введите название задачи",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
            .setNegativeButton("Отмена", null)
            .show()
    }

    // Редактирование задачи
    private fun editTask(position: Int) {

        val input = EditText(this)

        input.setText(tasks[position].title)
        input.setSingleLine(true)

        MaterialAlertDialogBuilder(this)
            .setTitle("Редактирование задачи")
            .setView(input)
            .setPositiveButton("Сохранить") { _, _ ->

                val title = input.text.toString().trim()

                if (title.isNotEmpty()) {

                    tasks[position].title = title

                    adapter.notifyItemChanged(position)

                    Toast.makeText(
                        this,
                        "Задача изменена",
                        Toast.LENGTH_SHORT
                    ).show()
                } else {

                    Toast.makeText(
                        this,
                        "Название не может быть пустым",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
            .setNegativeButton("Отмена", null)
            .show()
    }

    // Сортировка списка
    private fun sortTasks() {

        tasks.sortBy {
            it.title.lowercase()
        }

        adapter.notifyDataSetChanged()

        Toast.makeText(
            this,
            "Список отсортирован",
            Toast.LENGTH_SHORT
        ).show()
    }

    // Удаление задачи
    private fun setupSwipe() {

        val callback = object : ItemTouchHelper.SimpleCallback(
            0,
            ItemTouchHelper.LEFT
        ) {

            override fun onMove(
                recyclerView: RecyclerView,
                viewHolder: RecyclerView.ViewHolder,
                target: RecyclerView.ViewHolder
            ): Boolean {
                return false
            }

            override fun onSwiped(
                viewHolder: RecyclerView.ViewHolder,
                direction: Int
            ) {

                val position = viewHolder.bindingAdapterPosition

                if (position == RecyclerView.NO_POSITION) {
                    return
                }

                tasks.removeAt(position)

                adapter.notifyItemRemoved(position)

                Toast.makeText(
                    this@MainActivity,
                    "Задача удалена",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }

        ItemTouchHelper(callback)
            .attachToRecyclerView(binding.recyclerView)
    }
}