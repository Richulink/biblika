package com.example.biblikalearn.ui.study.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.biblikalearn.R
import com.example.biblikalearn.ui.data.StudySection

class SectionChipAdapter(
    private val onClick: (StudySection) -> Unit
) : ListAdapter<StudySection, SectionChipAdapter.SectionChipViewHolder>(DiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SectionChipViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_section_chip, parent, false)
        return SectionChipViewHolder(view)
    }

    override fun onBindViewHolder(holder: SectionChipViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class SectionChipViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val title: TextView = itemView.findViewById(R.id.textSectionTitle)

        fun bind(section: StudySection) {
            title.text = section.title

            itemView.setOnClickListener {
                onClick(section)
            }
        }
    }

    class DiffCallback : DiffUtil.ItemCallback<StudySection>() {
        override fun areItemsTheSame(oldItem: StudySection, newItem: StudySection) =
            oldItem.id == newItem.id

        override fun areContentsTheSame(oldItem: StudySection, newItem: StudySection) =
            oldItem == newItem
    }
}