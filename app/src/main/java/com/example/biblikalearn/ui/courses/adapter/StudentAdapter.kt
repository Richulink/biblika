package com.example.biblikalearn.ui.courses.adapter

import android.view.LayoutInflater
import android.view.View
import android.widget.CheckBox
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.biblikalearn.R
import com.example.biblikalearn.ui.data.Student
import android.view.ViewGroup as ViewGroup1

class StudentAdapter(
    private val onToggle: (Student) -> Unit
) : RecyclerView.Adapter<StudentAdapter.ViewHolder>() {

    private val items = mutableListOf<Student>()

    fun submitList(data: List<Student>) {
        items.clear()
        items.addAll(data)
        notifyDataSetChanged()
    }

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val name: TextView = view.findViewById(R.id.txtName)
        val check: CheckBox = view.findViewById(R.id.checkStudent)
    }

    override fun onCreateViewHolder(parent: ViewGroup1, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_student_select, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = items[position]

        holder.name.text = item.name

        // ⚠️ evitar bug de reciclado
        holder.check.setOnCheckedChangeListener(null)
        holder.check.isChecked = item.isSelected

        holder.check.setOnCheckedChangeListener { _, _ ->
            onToggle(item)
        }

        holder.itemView.setOnClickListener {
            holder.check.isChecked = !holder.check.isChecked
        }
    }

    override fun getItemCount(): Int = items.size
}