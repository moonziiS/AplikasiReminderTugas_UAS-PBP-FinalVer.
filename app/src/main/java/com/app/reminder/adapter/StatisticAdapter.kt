package com.app.reminder.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.app.reminder.R
import com.app.reminder.StatisticItem

class StatisticAdapter(
    private val statisticList: List<StatisticItem>
) : RecyclerView.Adapter<StatisticAdapter.StatisticViewHolder>() {

    class StatisticViewHolder(itemView: View) :
        RecyclerView.ViewHolder(itemView) {

        val tvTitle: TextView =
            itemView.findViewById(R.id.tvStatisticTitle)

        val tvValue: TextView =
            itemView.findViewById(R.id.tvStatisticValue)
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): StatisticViewHolder {

        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_statistic, parent, false)

        return StatisticViewHolder(view)
    }

    override fun onBindViewHolder(
        holder: StatisticViewHolder,
        position: Int
    ) {

        val item = statisticList[position]

        holder.tvTitle.text = item.title
        holder.tvValue.text = item.value
    }

    override fun getItemCount(): Int {

        return statisticList.size
    }
}