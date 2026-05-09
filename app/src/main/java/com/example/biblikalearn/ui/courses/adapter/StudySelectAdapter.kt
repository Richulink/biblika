package com.example.biblikalearn.ui.courses.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.CheckBox
import android.widget.LinearLayout
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.biblikalearn.R
import com.example.biblikalearn.ui.data.Study
import com.example.biblikalearn.ui.data.StudyUI
import com.example.biblikalearn.ui.data.StudyWithSections

class StudySelectAdapter(
    private val onStudyToggle: (StudyWithSections) -> Unit,
    private val onSectionToggle: () -> Unit // 👈 NUEVO
) : RecyclerView.Adapter<StudySelectAdapter.ViewHolder>() {

    private val items = mutableListOf<StudyWithSections>()

    fun submitList(data: List<StudyWithSections>) {
        items.clear()
        items.addAll(data)
        notifyDataSetChanged()
    }

    fun getItems(): List<StudyWithSections> = items

    // =============================
    // VIEW HOLDER
    // =============================
    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val title: TextView = view.findViewById(R.id.txtTitle)
        val check: CheckBox = view.findViewById(R.id.checkStudy)
        val containerSections: LinearLayout = view.findViewById(R.id.containerSections)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_study_select, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = items[position]

        // =============================
        // ESTUDIO
        // =============================
        holder.title.text = item.study.title

        holder.check.setOnCheckedChangeListener(null)
        holder.check.isChecked = item.isSelected

        holder.check.setOnCheckedChangeListener { _, _ ->
            onStudyToggle(item)
        }

        holder.itemView.setOnClickListener {
            holder.check.isChecked = !holder.check.isChecked
        }

        // =============================
        // SECCIONES
        // =============================
        holder.containerSections.removeAllViews()

        if (item.isSelected) {

            holder.containerSections.visibility = View.VISIBLE

            item.sections.forEach { section ->

                val checkBox = CheckBox(holder.itemView.context).apply {
                    text = section.title ?: "Sección"
                    isChecked = section.isSelected
                    setPadding(0, 8, 0, 8)
                }

                checkBox.setOnCheckedChangeListener { _, isChecked ->
                    section.isSelected = isChecked
                    onSectionToggle() // 👈 CLAVE
                }

                holder.containerSections.addView(checkBox)
            }

        } else {
            holder.containerSections.visibility = View.GONE
        }
    }

    override fun getItemCount(): Int = items.size
}