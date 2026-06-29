package com.app.reminder.adapter

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.app.reminder.R
import com.app.reminder.database.TaskEntity // 1. Ubah import ke database Room yang baru

class TaskAdapter(
    private val tasks: List<TaskEntity>, // 2. Ubah tipe data List menjadi TaskEntity
    private val onItemClick: (TaskEntity) -> Unit,
    private val onStatusClick: (TaskEntity) -> Unit,
    private val onItemLongClick: (TaskEntity) -> Unit
) : RecyclerView.Adapter<TaskAdapter.TaskViewHolder>() {

    class TaskViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvTitle: TextView = itemView.findViewById(R.id.tvTaskTitle)
        val tvMatkul: TextView = itemView.findViewById(R.id.tvTaskMatkul)
        val tvDeadline: TextView = itemView.findViewById(R.id.tvTaskDeadline)
        val tvDescription: TextView = itemView.findViewById(R.id.tvTaskDescription)
        val tvStatus: TextView = itemView.findViewById(R.id.tvTaskStatus)
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): TaskViewHolder {

        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.fragment_task, parent, false)

        return TaskViewHolder(view)
    }

    override fun onBindViewHolder(
        holder: TaskViewHolder,
        position: Int
    ) {

        val task = tasks[position]

        // Set data ke UI
        holder.tvTitle.text = task.judul
        holder.tvMatkul.text = task.matkul
        holder.tvDeadline.text = "Deadline: ${task.deadline}"
        holder.tvDescription.text = task.deskripsi

        // Atur status + warna menggunakan variabel dari TaskEntity
        if (task.selesai) {
            holder.tvStatus.text = "DONE"
            holder.tvStatus.setTextColor(
                Color.parseColor("#2E7D32")
            )
        } else {
            holder.tvStatus.text = "NOT DONE"
            holder.tvStatus.setTextColor(
                Color.parseColor("#AB0C0C")
            )
        }

        // Klik card → Detail
        holder.itemView.setOnClickListener {
            onItemClick(task)
        }

        // Klik lama → Hapus
        holder.itemView.setOnLongClickListener {
            onItemLongClick(task)
            true
        }

        // Klik status → Toggle DONE / NOT DONE
        holder.tvStatus.setOnClickListener {
            onStatusClick(task)
        }
    }

    override fun getItemCount(): Int {
        return tasks.size
    }
}