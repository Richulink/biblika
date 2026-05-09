package com.example.biblikalearn.ui.courses.sheeties

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.biblikalearn.R
import com.example.biblikalearn.ui.courses.adapter.ScheduleAdapter
import com.example.biblikalearn.ui.courses.adapter.StudySelectAdapter
import com.example.biblikalearn.ui.data.ScheduleItem
import com.example.biblikalearn.ui.data.SectionItem
import com.example.biblikalearn.ui.data.StudyUI
import com.example.biblikalearn.ui.data.StudyWithSections
import com.example.biblikalearn.ui.db.BibleRepository
import com.example.biblikalearn.ui.db.StudyDatabaseHelper
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class AssignStudiesBottomSheet(
    private val groupId: Long,
    private val startDate: Calendar,
    private val selectedDays: Set<Int>
) : BottomSheetDialogFragment() {

    private lateinit var repository: BibleRepository
    private lateinit var recycler: RecyclerView
    private lateinit var adapter: ScheduleAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {

        val view = inflater.inflate(R.layout.sheet_assign_studies, container, false)

        val helper = StudyDatabaseHelper(requireContext())
        repository = BibleRepository(helper)

        recycler = view.findViewById(R.id.recyclerStudies)

        recycler.layoutManager = LinearLayoutManager(requireContext())

        adapter = ScheduleAdapter()
        recycler.adapter = adapter

        loadSchedule()

        return view
    }

    // =============================
    // 📅 BUILD SCHEDULE
    // =============================
    private fun loadSchedule() {

        val studies = repository.getStudies()
        val assignedStudies = repository.getAssignedStudyIds(groupId)

        val sectionsOrdered = mutableListOf<Pair<String, String>>() // study, section

        studies.forEach { study ->

            if (!assignedStudies.contains(study.id.toLong())) return@forEach

            val assignedSections =
                repository.getAssignedSectionIds(groupId, study.id.toLong())

            repository.getSections(study.id)
                .filter { assignedSections.contains(it.id.toLong()) }
                .forEach { section ->
                    sectionsOrdered.add(
                        study.title to (section.title ?: "Sección")
                    )
                }
        }

        val result = mutableListOf<ScheduleItem>()

        val cal = startDate.clone() as Calendar
        val sdf = SimpleDateFormat("EEE d MMM yyyy", Locale.getDefault())

        var index = 0

        while (index < sectionsOrdered.size) {

            if (selectedDays.contains(cal.get(Calendar.DAY_OF_WEEK))) {

                val (study, section) = sectionsOrdered[index]

                result.add(
                    ScheduleItem(
                        date = sdf.format(cal.time),
                        studyTitle = study,
                        sectionTitle = section
                    )
                )

                index++
            }

            cal.add(Calendar.DAY_OF_MONTH, 1)
        }

        adapter.submitList(result)
    }

    // =============================
    // FULLSCREEN
    // =============================
    override fun onStart() {
        super.onStart()
        val bottomSheet = dialog?.findViewById<View>(
            com.google.android.material.R.id.design_bottom_sheet
        )
        bottomSheet?.let {
            val behavior = BottomSheetBehavior.from(it)
            behavior.state = BottomSheetBehavior.STATE_EXPANDED
            it.layoutParams.height = ViewGroup.LayoutParams.MATCH_PARENT
        }
    }
}