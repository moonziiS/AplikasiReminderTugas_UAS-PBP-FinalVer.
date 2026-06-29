package com.app.reminder

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.app.reminder.adapter.StatisticAdapter

class StatistikFragment : Fragment() {

    private lateinit var rvStatistic: RecyclerView

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {

        val view = inflater.inflate(
            R.layout.fragment_statistik,
            container,
            false
        )

        rvStatistic = view.findViewById(R.id.rvStatistic)

        rvStatistic.layoutManager = GridLayoutManager(requireContext(), 2)

        loadStatistic()

        return view
    }

    override fun onResume() {
        super.onResume()
        // Menggunakan onResume supaya saat user kembali ke halaman ini, data statistik otomatis ter-refresh
        loadStatistic()
    }

    private fun loadStatistic() {
        val taskManager = TaskManager(requireContext())

        // Mengambil data statistik langsung via Room Database Query yang efisien
        val total = taskManager.getTotalTasks()
        val selesai = taskManager.getCompletedTasks()
        val belum = taskManager.getActiveTasks()

        val progress = if (total == 0) {
            "0%"
        } else {
            "${(selesai * 100) / total}%"
        }

        val statisticList = listOf(
            StatisticItem(
                "Total Tugas",
                total.toString()
            ),
            StatisticItem(
                "Progress",
                progress
            ),
            StatisticItem(
                "Selesai",
                selesai.toString()
            ),
            StatisticItem(
                "Belum Selesai",
                belum.toString()
            )
        )

        rvStatistic.adapter = StatisticAdapter(statisticList)
    }
}