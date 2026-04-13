package com.example.biblikalearn.ui.study.adapter

import androidx.fragment.app.Fragment
import androidx.viewpager2.adapter.FragmentStateAdapter
import com.example.biblikalearn.ui.data.StudySection
import com.example.biblikalearn.ui.study.SectionPageFragment
import com.example.biblikalearn.ui.study.StudyHeaderFragment

class SectionPageAdapter(
    fragment: Fragment,
    private var studyTitle: String?,
    private var studyDescription: String?,
    private var indexes: List<String>,
    private var sections: List<StudySection>,
    private val onEdit: (StudySection) -> Unit,
    private val onDelete: (StudySection) -> Unit
) : FragmentStateAdapter(fragment) {

    override fun getItemCount(): Int = 1 + sections.size // portada + secciones

    override fun createFragment(position: Int): Fragment {
        return if (position == 0) {
            // Primera página: portada con título + índices
            StudyHeaderFragment.newInstance(studyTitle, studyDescription, indexes)
        } else {
            // Páginas de secciones
            val section = sections[position - 1]
            SectionPageFragment.newInstance(section, onEdit, onDelete)
        }
    }

    fun submitSections(newSections: List<StudySection>, newIndexes: List<String>) {
        sections = newSections
        indexes = newIndexes
        notifyDataSetChanged()
    }
}