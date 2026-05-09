package com.example.biblikalearn.ui.courses.sheeties

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.biblikalearn.R
import com.example.biblikalearn.ui.courses.adapter.StudentAdapter
import com.example.biblikalearn.ui.db.BibleRepository
import com.example.biblikalearn.ui.db.StudyDatabaseHelper
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.bottomsheet.BottomSheetDialogFragment

class AssignStudentsBottomSheet(
    private val groupId: Long
) : BottomSheetDialogFragment() {

    private lateinit var repository: BibleRepository
    private lateinit var recycler: RecyclerView
    private lateinit var adapter: StudentAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        val view = inflater.inflate(R.layout.sheet_assign_students, container, false)

        val helper = StudyDatabaseHelper(requireContext())
        repository = BibleRepository(helper)

        recycler = view.findViewById(R.id.recyclerStudents)
        recycler.layoutManager = LinearLayoutManager(requireContext())

        adapter = StudentAdapter { student ->
            repository.toggleStudent(groupId, student.id.toLong())
            student.isSelected = !student.isSelected
        }

        recycler.adapter = adapter

        loadData()

        return view
    }

    private fun loadData() {
        val students = repository.getAllStudents()
        val assigned = repository.getAssignedStudentIds(groupId)

        students.forEach {
            it.isSelected = assigned.contains(it.id.toLong())
        }

        adapter.submitList(students)
    }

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