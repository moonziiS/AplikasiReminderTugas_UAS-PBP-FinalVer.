package com.app.reminder

import android.os.Bundle
import android.view.LayoutInflater
import android.view.Menu
import android.view.MenuInflater
import android.view.MenuItem
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.app.reminder.adapter.TaskAdapter

class HomeFragment : Fragment() {

    private lateinit var rvTasks: RecyclerView
    private lateinit var tvEmptyState: TextView
    private lateinit var tvSeeAll: TextView
    private lateinit var tvHeader: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setHasOptionsMenu(true)
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {

        val view = inflater.inflate(
            R.layout.fragment_home,
            container,
            false
        )

        rvTasks = view.findViewById(R.id.rvTasks)
        tvEmptyState = view.findViewById(R.id.tvEmptyState)
        tvSeeAll = view.findViewById(R.id.tvSeeAll)
        tvHeader = view.findViewById(R.id.tvHeader)

        rvTasks.layoutManager = LinearLayoutManager(requireContext())

        tvSeeAll.setOnClickListener {
            parentFragmentManager.beginTransaction()
                .replace(
                    R.id.fragmentContainer,
                    ListTugasFragment()
                )
                .addToBackStack(null)
                .commit()
        }

        loadTasks()

        return view
    }

    override fun onResume() {
        super.onResume()
        loadTasks()
    }

    private fun loadTasks() {
        val taskManager = TaskManager(requireContext())
        val tasks = taskManager.getAllTasks()
        val recentTasks = tasks.take(3)

        if (tasks.size > 3) {
            tvSeeAll.visibility = View.VISIBLE
            tvHeader.text = "Tugas Terbaru (3 dari ${tasks.size})"
        } else {
            tvSeeAll.visibility = View.GONE
            tvHeader.text = "Tugas Terbaru"
        }

        if (tasks.isEmpty()) {
            tvEmptyState.visibility = View.VISIBLE
            rvTasks.visibility = View.GONE
        } else {
            tvEmptyState.visibility = View.GONE
            rvTasks.visibility = View.VISIBLE

            val adapter = TaskAdapter(
                recentTasks,
                onItemClick = { task ->
                    EditTaskDialogFragment
                        .newInstance(task)
                        .show(parentFragmentManager, "EditTaskDialog")
                },
                onStatusClick = { task ->
                    val updatedTask = task.copy(selesai = !task.selesai)
                    taskManager.updateTask(updatedTask)
                    loadTasks()
                },
                onItemLongClick = { task ->
                    AlertDialog.Builder(requireContext())
                        .setTitle("Hapus Tugas")
                        .setMessage("Apakah kamu yakin ingin menghapus tugas '${task.judul}'?")
                        .setPositiveButton("Ya") { _, _ ->
                            taskManager.deleteTask(task)
                            loadTasks()
                        }
                        .setNegativeButton("Batal", null)
                        .show()
                }
            )
            rvTasks.adapter = adapter
        }
    }

    override fun onCreateOptionsMenu(menu: Menu, inflater: MenuInflater) {
        inflater.inflate(R.menu.toolbar_menu, menu)
        super.onCreateOptionsMenu(menu, inflater)
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.action_add -> {
                parentFragmentManager.beginTransaction()
                    .replace(
                        R.id.fragmentContainer,
                        TambahTugas()
                    )
                    .addToBackStack(null)
                    .commit()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }
}