package com.app.reminder.adapter

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.app.reminder.R
import com.app.reminder.database.TaskEntity // 1. Ubah import ke database Room yang baru

class TaskListAdapter(
    private val tasks: List<TaskEntity>,
    private val onItemClick: (TaskEntity) -> Unit,
    private val onItemLongClick: (TaskEntity) -> Unit,
    private val onStatusClick: (TaskEntity) -> Unit
) : RecyclerView.Adapter<TaskListAdapter.TaskListViewHolder>() {
    class TaskListViewHolder(itemView: View) :
        RecyclerView.ViewHolder(itemView) {
        val tvTitle: TextView =
            itemView.findViewById(R.id.tvListTitle)
        val tvMatkul: TextView =
            itemView.findViewById(R.id.tvListMatkul)
        val tvDeadline: TextView =
            itemView.findViewById(R.id.tvListDeadline)
        val tvStatus: TextView =
            itemView.findViewById(R.id.tvListStatus)
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): TaskListViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(
                R.layout.item_task_list,
                parent,
                false
            )
        return TaskListViewHolder(view)
    }

    override fun onBindViewHolder(
        holder: TaskListViewHolder,
        position: Int
    ) {
        val task = tasks[position]
        holder.tvTitle.text = task.judul
        holder.tvMatkul.text = task.matkul
        holder.tvDeadline.text = "Deadline: ${task.deadline}"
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
        holder.itemView.setOnClickListener {
            onItemClick(task)
        }

        holder.itemView.setOnLongClickListener {
            onItemLongClick(task)
            true
        }

        holder.tvStatus.setOnClickListener {
            onStatusClick(task)
        }
    }

    override fun getItemCount(): Int {
        return tasks.size
    }
}