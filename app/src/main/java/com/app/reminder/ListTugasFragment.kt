package com.app.reminder

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Spinner
import android.widget.TextView
import androidx.appcompat.widget.SearchView
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.appcompat.app.AlertDialog
import com.app.reminder.adapter.TaskListAdapter
import com.app.reminder.database.TaskEntity

class ListTugasFragment : Fragment() {

    private lateinit var rvTaskList: RecyclerView
    private lateinit var tvEmptyTask: TextView
    private lateinit var svTask: SearchView
    private lateinit var spSort: Spinner
    private lateinit var spFilterMatkul: Spinner
    private lateinit var taskManager: TaskManager

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {

        val view = inflater.inflate(
            R.layout.fragment_list_tugas,
            container,
            false
        )

        rvTaskList = view.findViewById(R.id.rvTaskList)
        tvEmptyTask = view.findViewById(R.id.tvEmptyTask)
        svTask = view.findViewById(R.id.svTask)
        spSort = view.findViewById(R.id.spSort)
        spFilterMatkul = view.findViewById(R.id.spFilterMatkul)

        taskManager = TaskManager(requireContext())
        rvTaskList.layoutManager = LinearLayoutManager(requireContext())

        setupDropdowns()
        setupSearchView()

        // Ambil data awal secara default
        applyFilterAndSort()

        return view
    }

    override fun onResume() {
        super.onResume()
        applyFilterAndSort()
    }

    private fun setupSearchView() {
        svTask.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean = false
            override fun onQueryTextChange(newText: String?): Boolean {
                applyFilterAndSort()
                return true
            }
        })
    }

    private fun setupDropdowns() {
        // Pilihan Urutan (Sorting)
        val sortOptions = arrayOf("Bawaan", "Deadline Terdekat", "Nama A-Z", "Nama Z-A", "Selesai", "Belum Selesai")
        val sortAdapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, sortOptions)
        sortAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spSort.adapter = sortAdapter

        // Pilihan Filter Mata Kuliah secara dinamis diambil dari database
        val allTasks = taskManager.getAllTasks()
        val matkulList = mutableListOf("Semua Matkul")
        // Ambil nama matkul yang unik (tidak duplikat) dari database tugas
        matkulList.addAll(allTasks.map { it.matkul }.distinct())

        val filterAdapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, matkulList)
        filterAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spFilterMatkul.adapter = filterAdapter

        // Listener klik dropdown
        val itemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                applyFilterAndSort()
            }
            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }

        spSort.onItemSelectedListener = itemSelectedListener
        spFilterMatkul.onItemSelectedListener = itemSelectedListener
    }

    // Fungsi Inti yang menyatukan Search, Filter, dan Sorting agar tidak tabrakan
    private fun applyFilterAndSort() {
        val keyword = svTask.query.toString().trim()
        val selectedSort = spSort.selectedItem?.toString() ?: "Bawaan"
        val selectedMatkul = spFilterMatkul.selectedItem?.toString() ?: "Semua Matkul"

        // 1. Eksekusi Sorting dasar dari Database Room
        var listHasil: List<TaskEntity> = when (selectedSort) {
            "Deadline Terdekat" -> taskManager.sortByDeadline()
            "Nama A-Z" -> taskManager.sortByAZ()
            "Nama Z-A" -> taskManager.sortByZA()
            "Selesai" -> taskManager.sortDone()
            "Belum Selesai" -> taskManager.sortNotDone()
            else -> taskManager.getAllTasks()
        }

        // 2. Terapkan penyaringan Filter Mata Kuliah jika bukan "Semua Matkul"
        if (selectedMatkul != "Semua Matkul") {
            listHasil = listHasil.filter { it.matkul == selectedMatkul }
        }

        // 3. Terapkan penyaringan Search Kata Kunci jika kolom teks diisi
        if (keyword.isNotEmpty()) {
            listHasil = listHasil.filter { it.judul.contains(keyword, ignoreCase = true) }
        }

        // Tampilkan hasil ke RecyclerView
        updateUI(listHasil)
    }

    private fun updateUI(tasks: List<TaskEntity>) {
        if (tasks.isEmpty()) {
            tvEmptyTask.visibility = View.VISIBLE
            rvTaskList.visibility = View.GONE
            tvEmptyTask.text = "Tidak ada tugas yang cocok."
        } else {
            tvEmptyTask.visibility = View.GONE
            rvTaskList.visibility = View.VISIBLE

            val adapter = TaskListAdapter(
                tasks,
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
                            applyFilterAndSort()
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
                    applyFilterAndSort()
                }
            )

            rvTaskList.adapter = adapter
        }
    }
}