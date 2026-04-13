package com.example.biblikalearn.ui.study

import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import androidx.appcompat.app.AlertDialog
import androidx.core.view.GravityCompat
import androidx.drawerlayout.widget.DrawerLayout
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.viewpager2.widget.ViewPager2
import com.example.biblikalearn.R
import com.example.biblikalearn.ui.data.StudySection
import com.example.biblikalearn.ui.db.BibleRepository
import com.example.biblikalearn.ui.db.ExamDatabaseHelper
import com.example.biblikalearn.ui.learn.LearnFragment
import com.example.biblikalearn.ui.study.PDF.StudyPdfGenerator
import com.example.biblikalearn.ui.study.adapter.SectionPageAdapter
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

    private lateinit var adapter: SectionPageAdapter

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

        val pager = view.findViewById<ViewPager2>(R.id.viewPagerSections)

        pager.setPageTransformer { page, position ->
            when {
                position < -1 -> {
                    // Página fuera de la izquierda
                    page.alpha = 0f
                }
                position <= 0 -> {
                    // Página actual (visible y al frente)
                    page.alpha = 1f
                    page.translationX = 0f
                    page.scaleX = 1f
                    page.scaleY = 1f
                    page.elevation = 10f // al frente
                }
                position <= 1 -> {
                    // Página entrante (desde la derecha, detrás)
                    page.alpha = 1 - position
                    page.translationX = page.width * -position
                    val scaleFactor = MIN_SCALE + (1 - Math.abs(position)) * (1 - MIN_SCALE)
                    page.scaleX = scaleFactor
                    page.scaleY = scaleFactor
                    page.elevation = 0f // detrás
                }
                else -> {
                    // Página fuera de la derecha
                    page.alpha = 0f
                }
            }
        }

        adapter = SectionPageAdapter(
            this,
            studyTitle,
            studyDescription,
            emptyList(), // índices iniciales
            emptyList(), // secciones iniciales
            onEdit = { section ->
                val bottomSheet = CreateSectionBottomSheet(studyId, section) { updated ->
                    repository.updateSection(updated)
                    reloadSections()
                }
                bottomSheet.show(parentFragmentManager, "EditSectionBottomSheet")
            },
            onDelete = { section ->
                val dialogView = LayoutInflater.from(requireContext())
                    .inflate(R.layout.dialog_confirm_delete, null)

                val btnCancel = dialogView.findViewById<Button>(R.id.btnCancel)
                val btnAccept = dialogView.findViewById<Button>(R.id.btnAccept)

                val dialog = AlertDialog.Builder(requireContext())
                    .setView(dialogView)
                    .create()

                btnCancel.setOnClickListener {
                    dialog.dismiss()
                }

                btnAccept.setOnClickListener {
                    repository.deleteSection(section.id)
                    reloadSections()
                    dialog.dismiss()
                }

                dialog.show()
            }
        )

        pager.adapter = adapter
        reloadSections()

        val toolbar = view.findViewById<MaterialToolbar>(R.id.headerToolbarDetail)
        toolbar.title = studyTitle
        toolbar.subtitle = studyDescription

        toolbar.setNavigationOnClickListener {
            val drawerLayout = requireActivity().findViewById<DrawerLayout>(R.id.drawer_layout)
            drawerLayout.openDrawer(GravityCompat.START)
        }

        toolbar.setOnMenuItemClickListener { item ->
            when (item.itemId) {
                R.id.action_add -> {
                    val bottomSheet = CreateSectionBottomSheet(studyId, null) { newSection ->
                        repository.saveSection(studyId, newSection.title, newSection.content)
                        reloadSections()
                    }
                    bottomSheet.show(parentFragmentManager, "CreateSectionBottomSheet")
                    true
                }

                R.id.action_generate_pdf -> {
                    generatePdfForStudy()
                    true
                }

                else -> false
            }
        }

        return view
    }

    private fun reloadSections() {
        val sections = repository.getSections(studyId)

        // Generar lista de índices (ejemplo: títulos de cada sección)
        val indexes = sections.mapIndexed { i, s -> "${i + 1}. ${s.title}" }
        adapter.submitSections(sections, indexes)
    }

    // Método para generar el PDF
    private fun generatePdfForStudy() {
        val sections = repository.getSections(studyId).filter { it.id != -1 }

        val generator = StudyPdfGenerator(
            requireContext(),
            studyTitle ?: "",
            studyDescription ?: "",
            studyCreatedAt.toString(), // podés formatear la fecha si querés
            studyTags ?: "",
            sections
        )
        generator.generate()
    }

    companion object {
        private const val MIN_SCALE = 0.75f
    }
}



/*
   // Log completo del estudio
        Log.d("StudyDetailFragment", "===== Estudio =====")
        Log.d("StudyDetailFragment", "Título: $studyTitle")
        Log.d("StudyDetailFragment", "Descripción: $studyDescription")
        Log.d("StudyDetailFragment", "Tags: $studyTags")
        Log.d("StudyDetailFragment", "Creado en: $studyCreatedAt")
        Log.d("StudyDetailFragment", "Total de secciones: ${sections.size}")

        sections.forEachIndexed { index, section ->
            Log.d("StudyDetailFragment", "----- Sección ${index + 1} -----")
            Log.d("StudyDetailFragment", "ID: ${section.id}")
            Log.d("StudyDetailFragment", "Título: ${section.title}")
            Log.d("StudyDetailFragment", "Contenido:\n${section.content}")
        }
 */