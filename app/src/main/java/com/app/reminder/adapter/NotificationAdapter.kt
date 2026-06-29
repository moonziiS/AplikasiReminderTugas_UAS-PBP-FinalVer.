package com.app.reminder.adapter

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.app.reminder.R
import com.app.reminder.database.TaskEntity
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class NotificationAdapter(
    private val tasks: List<TaskEntity>
) : RecyclerView.Adapter<NotificationAdapter.NotificationViewHolder>() {

    class NotificationViewHolder(itemView: View) :
        RecyclerView.ViewHolder(itemView) {

        val tvTitle: TextView =
            itemView.findViewById(R.id.tvNotifTitle)
        val tvJudul: TextView =
            itemView.findViewById(R.id.tvNotifJudul)
        val tvMatkul: TextView =
            itemView.findViewById(R.id.tvNotifMatkul)
        val tvDeadline: TextView =
            itemView.findViewById(R.id.tvNotifDeadline)
        val tvStatus: TextView =
            itemView.findViewById(R.id.tvNotifStatus)
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): NotificationViewHolder {

        val view = LayoutInflater.from(parent.context)
            .inflate(
                R.layout.item_notification,
                parent,
                false
            )
        return NotificationViewHolder(view)
    }

    override fun onBindViewHolder(
        holder: NotificationViewHolder,
        position: Int
    ) {

        val task = tasks[position]
        holder.tvJudul.text =
            "Judul: ${task.judul}"
        holder.tvMatkul.text =
            "Matkul: ${task.matkul}"
        holder.tvDeadline.text =
            "Deadline: ${task.deadline}"

        val formatter = SimpleDateFormat(
            "dd MMM yyyy",
            Locale.ENGLISH
        )

        val today =
            formatter.format(Calendar.getInstance().time)

        if (task.deadline == today) {
            holder.tvTitle.text =
                "🔔 Reminder Deadline"
            holder.tvStatus.text =
                "🚨 Hari Ini"
            holder.tvStatus.setTextColor(
                Color.parseColor("#D32F2F")
            )

        } else {
            holder.tvTitle.text =
                "🔔 Reminder Deadline"
            holder.tvStatus.text =
                "⏳ Besok"
            holder.tvStatus.setTextColor(
                Color.parseColor("#F9A825")
            )
        }
    }

    override fun getItemCount(): Int {
        return tasks.size
    }
}