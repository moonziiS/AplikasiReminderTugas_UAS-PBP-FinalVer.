package com.app.reminder

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.CalendarView
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.appcompat.app.AlertDialog
import com.app.reminder.adapter.TaskListAdapter
import com.app.reminder.database.TaskEntity
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class KalenderFragment : Fragment() {

    private lateinit var calendarView: CalendarView
    private lateinit var rvCalendarTasks: RecyclerView
    private lateinit var tvNoCalendarTask: TextView
    private lateinit var tvSelectedDateTitle: TextView
    private lateinit var taskManager: TaskManager

    private var currentDateSelected = ""

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        val view = inflater.inflate(R.layout.fragment_kalender, container, false)

        calendarView = view.findViewById(R.id.calendarView)
        rvCalendarTasks = view.findViewById(R.id.rvCalendarTasks)
        tvNoCalendarTask = view.findViewById(R.id.tvNoCalendarTask)
        tvSelectedDateTitle = view.findViewById(R.id.tvSelectedDateTitle)

        taskManager = TaskManager(requireContext())
        rvCalendarTasks.layoutManager = LinearLayoutManager(requireContext())

        // Format tanggal hari ini secara default pas pertama kali dibuka
        val sdf = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
        currentDateSelected = sdf.format(Calendar.getInstance().time)
        tvSelectedDateTitle.text = "Tugas Hari Ini ($currentDateSelected):"

        // Listener saat user mengubah tanggal di kalender
        calendarView.setOnDateChangeListener { _, year, month, dayOfMonth ->
            val cal = Calendar.getInstance()
            cal.set(year, month, dayOfMonth)
            currentDateSelected = sdf.format(cal.time)

            tvSelectedDateTitle.text = "Tugas Tanggal $currentDateSelected:"
            filterTasksByDate(currentDateSelected)
        }

        return view
    }

    override fun onResume() {
        super.onResume()
        // Muat ulang data jika user kembali dari mengedit tugas
        filterTasksByDate(currentDateSelected)
    }

    private fun filterTasksByDate(date: String) {
        // Ambil semua tugas dari Room, lalu filter yang datenya cocok dengan string deadline
        // (Misal format tersimpan di database: "29 Jun 2026")
        val allTasks = taskManager.getAllTasks()
        val tasksOnThisDay = allTasks.filter { it.deadline.equals(date, ignoreCase = true) }

        if (tasksOnThisDay.isEmpty()) {
            tvNoCalendarTask.visibility = View.VISIBLE
            rvCalendarTasks.visibility = View.GONE
        } else {
            tvNoCalendarTask.visibility = View.GONE
            rvCalendarTasks.visibility = View.VISIBLE

            val adapter = TaskListAdapter(
                tasksOnThisDay,
                onItemClick = { task ->
                    EditTaskDialogFragment
                        .newInstance(task)
                        .show(parentFragmentManager, "EditTaskDialog")

                },
                onItemLongClick = { task ->
                    AlertDialog.Builder(requireContext())
                        .setTitle("Hapus Tugas")
                        .setMessage("Apakah kamu yakin ingin menghapus tugas '${task.judul}'?")
                        .setPositiveButton("Ya") { _, _ ->
                            taskManager.deleteTask(task)
                            filterTasksByDate(currentDateSelected)
                        }
                        .setNegativeButton("Batal", null)
                        .show()
                },
                onStatusClick = { task ->
                    val updatedTask =
                        task.copy(
                            selesai = !task.selesai
                        )
                    taskManager.updateTask(updatedTask)
                    filterTasksByDate(currentDateSelected)
                }
            )

            rvCalendarTasks.adapter = adapter
        }
    }
}