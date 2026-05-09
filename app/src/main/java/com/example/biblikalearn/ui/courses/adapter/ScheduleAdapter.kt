package com.example.biblikalearn.ui.courses.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.biblikalearn.R
import com.example.biblikalearn.ui.data.ScheduleItem

class ScheduleAdapter : RecyclerView.Adapter<ScheduleAdapter.ViewHolder>() {

    private val items = mutableListOf<ScheduleItem>()

    fun submitList(data: List<ScheduleItem>) {
        items.clear()
        items.addAll(data)
        notifyDataSetChanged()
    }

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val txtDate: TextView = view.findViewById(R.id.txtDate)
        val txtStudy: TextView = view.findViewById(R.id.txtStudy)
        val txtSection: TextView = view.findViewById(R.id.txtSection)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_schedule, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = items[position]

        holder.txtDate.text = item.date
        holder.txtStudy.text = item.studyTitle
        holder.txtSection.text = item.sectionTitle
    }

    override fun getItemCount(): Int = items.size
}
