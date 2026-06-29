package com.app.reminder

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.app.reminder.adapter.NotificationAdapter
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class NotifikasiFragment : Fragment() {
    private lateinit var rvNotification: RecyclerView

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {

        val view = inflater.inflate(
            R.layout.fragment_notifikasi,
            container,
            false
        )

        rvNotification =
            view.findViewById(R.id.rvNotification)

        rvNotification.layoutManager =
            LinearLayoutManager(requireContext())

        val taskManager =
            TaskManager(requireContext())

        val allTasks =
            taskManager.getAllTasks()

        val formatter = SimpleDateFormat(
            "dd MMM yyyy",
            Locale.ENGLISH
        )

        val today =
            formatter.format(Calendar.getInstance().time)

        val tomorrowCalendar =
            Calendar.getInstance()

        tomorrowCalendar.add(
            Calendar.DAY_OF_YEAR,
            1
        )

        val tomorrow =
            formatter.format(
                tomorrowCalendar.time
            )

        val urgentTasks =
            allTasks.filter {
                !it.selesai &&
                        (
                                it.deadline.equals(today, true)
                                        ||
                                        it.deadline.equals(tomorrow, true)
                                )

            }

        rvNotification.adapter =
            NotificationAdapter(
                urgentTasks
            )
        return view
    }
}