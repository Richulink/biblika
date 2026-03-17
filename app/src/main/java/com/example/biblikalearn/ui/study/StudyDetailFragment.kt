package com.example.biblikalearn.ui.study

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.GravityCompat
import androidx.drawerlayout.widget.DrawerLayout
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.biblikalearn.R
import com.example.biblikalearn.ui.data.StudySection
import com.example.biblikalearn.ui.db.BibleRepository
import com.example.biblikalearn.ui.db.ExamDatabaseHelper
import com.example.biblikalearn.ui.study.adapter.SectionsAdapter
import com.example.biblikalearn.ui.study.sheeties.CreateSectionBottomSheet
import com.google.android.material.appbar.MaterialToolbar

class StudyDetailFragment : Fragment() {

    private lateinit var repository: BibleRepository
    private var studyId: Int = -1
    private var studyTitle: String? = null
    private var studyDescription: String? = null
    private var studyCreatedAt: Long = 0L
    private var studyTags: String? = null

    private lateinit var adapter: SectionsAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        studyId = requireArguments().getInt("studyId")
        studyTitle = requireArguments().getString("studyTitle")
        studyDescription = requireArguments().getString("studyDescription")
        studyCreatedAt = requireArguments().getLong("studyCreatedAt")
        studyTags = requireArguments().getString("studyTags")
        repository = BibleRepository(ExamDatabaseHelper(requireContext()))
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        val view = inflater.inflate(R.layout.fragment_study_detail, container, false)

        val recycler = view.findViewById<RecyclerView>(R.id.recyclerSections)
        recycler.layoutManager = LinearLayoutManager(requireContext())

        adapter = SectionsAdapter(
            onEdit = { section ->
                val bottomSheet = CreateSectionBottomSheet(studyId, section) { updated ->
                    repository.updateSection(updated)
                    reloadSections()
                }
                bottomSheet.show(parentFragmentManager, "EditSectionBottomSheet")
            },
            onDelete = { section ->
                repository.deleteSection(section.id)
                reloadSections()
            }
        )
        recycler.adapter = adapter



        reloadSections()


        val toolbar = view.findViewById<MaterialToolbar>(R.id.headerToolbarDetail)
        toolbar.title = studyTitle

// Navegación lateral
        toolbar.setNavigationOnClickListener {
            val drawerLayout = requireActivity().findViewById<DrawerLayout>(R.id.drawer_layout)
            drawerLayout.openDrawer(GravityCompat.START)
        }

// Menú del toolbar
        toolbar.setOnMenuItemClickListener { item ->
            when (item.itemId) {
                R.id.action_add -> {
                    // Abrir el bottom sheet para crear sección
                    val bottomSheet = CreateSectionBottomSheet(studyId, null) { newSection ->
                        repository.saveSection(studyId, newSection.title, newSection.content)
                        reloadSections()
                    }
                    bottomSheet.show(parentFragmentManager, "CreateSectionBottomSheet")
                    true
                }

                else -> false
            }
        }



        return view
    }

    private fun reloadSections() {
        val sections = repository.getSections(studyId)

        // Inyectar título y descripción como primer ítem
        val headerSection = StudySection(
            id = -1,
            studyId = studyId,
            orderIndex = -1,
            title = studyTitle,
            content = studyDescription
        )

        val listWithHeader = listOf(headerSection) + sections
        adapter.submitList(listWithHeader)
    }
}
